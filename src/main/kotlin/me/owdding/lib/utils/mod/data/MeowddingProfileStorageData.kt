package me.owdding.lib.utils.mod.data

import com.google.gson.JsonObject
import com.google.gson.JsonParser
import com.mojang.serialization.Codec
import me.owdding.ktmodules.Module
import me.owdding.lib.utils.mod.MeowddingMod
import org.apache.commons.io.FileUtils
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.base.predicates.TimePassed
import tech.thatgravyboat.skyblockapi.api.events.hypixel.FreshHypixelAlphaDetectedEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.ProfileDeleteDataEvent
import tech.thatgravyboat.skyblockapi.api.events.profile.ProfileChangeEvent
import tech.thatgravyboat.skyblockapi.api.events.time.TickEvent
import tech.thatgravyboat.skyblockapi.api.location.LocationAPI
import tech.thatgravyboat.skyblockapi.helpers.McPlayer
import tech.thatgravyboat.skyblockapi.utils.Scheduling
import tech.thatgravyboat.skyblockapi.utils.json.Json.toDataOrThrow
import tech.thatgravyboat.skyblockapi.utils.json.Json.toJson
import tech.thatgravyboat.skyblockapi.utils.json.Json.toJsonOrThrow
import tech.thatgravyboat.skyblockapi.utils.json.Json.toPrettyString
import tech.thatgravyboat.skyblockapi.utils.json.JsonObject
import java.nio.file.Path
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.experimental.ExperimentalTypeInference
import kotlin.io.path.createParentDirectories
import kotlin.io.path.deleteIfExists
import kotlin.io.path.exists
import kotlin.io.path.isDirectory
import kotlin.io.path.isRegularFile
import kotlin.io.path.readText
import kotlin.io.path.relativeTo
import kotlin.io.path.useDirectoryEntries

public class MeowddingProfileStorageData<T : Any> internal constructor(
    private val version: Int = 0,
    private val mod: MeowddingMod,
    private val defaultData: () -> T,
    fileName: String,
    public val codec: (Int) -> Codec<T>,
    private val differentAlphaData: Boolean,
) {
    public fun get(): T? {
        if (!isCurrentlyActive()) {
            saveActiveToSystem()
            load()
        }

        return if (shouldUseAlphaData()) getOrCreateAlphaData()
        else data
    }

    public fun set(new: T) {
        if (!isCurrentlyActive()) {
            saveActiveToSystem()
            load()
        }

        if (shouldUseAlphaData()) alphaData = new
        else data = new
        save()
    }

    public fun save() {
        if (shouldUseAlphaData()) requiresAlphaSave.add(this)
        else requiresSave.add(this)
    }

    @JvmName("editBoolean")
    @OptIn(ExperimentalTypeInference::class)
    @OverloadResolutionByLambdaReturnType
    public inline fun edit(edit: T.() -> Boolean) {
        contract {
            callsInPlace(edit, InvocationKind.AT_MOST_ONCE)
        }
        val data = get() ?: return
        if (edit(data)) save()
    }

    @OptIn(ExperimentalTypeInference::class)
    @OverloadResolutionByLambdaReturnType
    public inline fun edit(edit: T.() -> Unit?) {
        contract {
            callsInPlace(edit, InvocationKind.AT_MOST_ONCE)
        }
        val data = get() ?: return
        if (edit(data) != null) save()
    }

    init {
        allStorageDatas.add(this)
    }

    private val fileName = "${fileName.removePrefix(".json")}.json"

    private val defaultPath get() = mod.storagePath
    private val defaultAlphaPath get() = defaultPath.resolve("alpha")

    private fun isCurrentlyActive() = lastProfile != null && hasProfile() && currentProfile == lastProfile
    private fun shouldUseAlphaData() = differentAlphaData && LocationAPI.onAlpha

    private var data: T? = null
    private var alphaData: T? = null

    private var lastPath: Path? = null
    private var lastAlphaPath: Path? = null
    private var lastProfile: String? = null

    private val currentCodec = codec(version)

    private fun copyData(): T {
        mod.debug("Copying data from ${lastPath?.relativeTo(defaultPath)} for alpha data")
        val data = data
        if (data == null) {
            mod.debug("data is null for ${lastPath?.relativeTo(defaultPath)}, creating default instead")
            return defaultData()
        }
        try {
            // we convert to json and then back to make a new copy of the data and not just a reference to it
            return data.toJsonOrThrow(currentCodec).toDataOrThrow(currentCodec)
        } catch (e: Exception) {
            mod.error("Failed to copy $data to alphaData ", e)
            return defaultData()
        }
    }

    private fun getOrCreateAlphaData(): T? {
        var alphaData = alphaData
        if (alphaData == null) {
            alphaData = loadData(lastAlphaPath, ::copyData)
            this.alphaData = alphaData
        }
        return alphaData
    }

    private fun Path.profile(profileName: String) =
        resolve(McPlayer.uuid.toString())
            .resolve(profileName)
            .resolve(this@MeowddingProfileStorageData.fileName)

    public fun load() {
        if (!hasProfile()) {
            return
        }

        if (requiresSave.remove(this)) {
            saveToSystem()
        }

        if (requiresAlphaSave.remove(this)) {
            saveAlphaToSystem()
        }

        lastProfile = currentProfile
        val profile = lastProfile ?: return

        lastPath = defaultPath.profile(profile)

        lastAlphaPath = defaultAlphaPath.profile(profile)

        data = loadData(lastPath, defaultData)

        alphaData = null // alpha data it only initialized if necessary
    }

    private fun deleteProfile(profileName: String) {
        val path = defaultPath.profile(profileName)
        val alphaPath = defaultAlphaPath.profile(profileName)

        if (path.isRegularFile()) path.deleteIfExists()
        if (alphaPath.isRegularFile()) alphaPath.deleteIfExists()
        if (profileName == lastProfile) {
            mod.info("Deleted profile $profileName is the same as current one")
            data = null
            alphaData = null
        }
    }

    private fun loadData(path: Path?, default: () -> T): T? {
        if (path == null) return null
        if (!path.exists()) {
            path.createParentDirectories()
            return default()
        }

        var readJson: JsonObject? = null

        return try {
            readJson = JsonParser.parseString(path.readText()) as JsonObject
            val version = readJson.get("@${mod.MOD_ID}:version").asInt
            val data = readJson.get("@${mod.MOD_ID}:data")
            val codec = codec(version)

            data.toDataOrThrow(codec)
        } catch (e: Exception) {
            mod.error("Failed to load ${path.relativeTo(defaultPath)}. (json: $readJson)", e)
            default()
        }
    }

    private fun deleteAlpha() {
        val profilesPath = defaultAlphaPath.resolve(McPlayer.uuid.toString())
        if (!profilesPath.isDirectory()) return
        profilesPath.useDirectoryEntries { profileFolders ->
            profileFolders.filter { it.isDirectory() }.forEach { profilePath ->
                val file = profilePath.resolve(fileName)
                if (file.isRegularFile()) file.deleteIfExists()
            }
        }
        alphaData = null // we uninitialize alpha data, in case its already loaded
    }


    private fun saveActiveToSystem() {
        if (shouldUseAlphaData()) saveAlphaToSystem()
        else saveToSystem()
    }

    private fun saveDataToPath(lastPath: Path?, data: T?) {
        if (lastPath == null || data == null) return
        try {
            val version = this.version
            val codec = this.codec(version)
            val json = JsonObject {
                this["@${mod.MOD_ID}:version"] = version
                this["@${mod.MOD_ID}:data"] = data.toJson(codec) ?: return mod.warn("Failed to encode $data to json to path $${lastPath.relativeTo(defaultPath)}")
            }
            FileUtils.write(lastPath.toFile(), json.toPrettyString(), Charsets.UTF_8)
            mod.debug("saved ${lastPath.relativeTo(defaultPath)}")
        } catch (e: Exception) {
            mod.error("Failed to save $data to ${lastPath.relativeTo(defaultPath)}", e)
        }
    }

    private fun saveToSystem() {
        saveDataToPath(lastPath, data)
    }

    private fun saveAlphaToSystem() {
        saveDataToPath(lastAlphaPath, alphaData)
    }

    @Module
    internal companion object {
        val allStorageDatas = mutableSetOf<MeowddingProfileStorageData<*>>()
        val requiresSave = mutableSetOf<MeowddingProfileStorageData<*>>()
        val requiresAlphaSave = mutableSetOf<MeowddingProfileStorageData<*>>()
        var currentProfile: String? = null

        @Subscription
        private fun onProfileSwitch(event: ProfileChangeEvent) {
            currentProfile = event.name
            Scheduling.async { allStorageDatas.forEach { it.load() } }
        }

        @Subscription(FreshHypixelAlphaDetectedEvent::class)
        private fun onNewAlpha() {
            allStorageDatas.forEach { it.deleteAlpha() }
        }

        @Subscription
        private fun onProfileDelete(event: ProfileDeleteDataEvent) {
            Scheduling.async { allStorageDatas.forEach { it.deleteProfile(event.profileName) } }
        }

        @Subscription(TickEvent::class)
        @TimePassed("5s")
        private fun onTick() {
            MeowddingStorageData.clearAndRun(requiresSave) { it.saveToSystem() }
            MeowddingStorageData.clearAndRun(requiresAlphaSave) { it.saveAlphaToSystem() }
        }

        private fun hasProfile() = currentProfile != null
    }
}
