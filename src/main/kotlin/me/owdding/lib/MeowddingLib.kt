package me.owdding.lib

import com.mojang.brigadier.arguments.StringArgumentType
import com.mojang.serialization.Codec
import com.teamresourceful.resourcefulconfig.api.client.ResourcefulConfigScreen
import com.teamresourceful.resourcefulconfig.api.loader.Configurator
import com.teamresourceful.resourcefulconfig.api.types.ResourcefulConfig
import me.owdding.ktmodules.AutoCollect
import me.owdding.ktmodules.Module
import me.owdding.lib.compat.HiddenElementRenderer
import me.owdding.lib.compat.meowdding.MeowddingConfigTranslationChecker
import me.owdding.lib.config.MeowddingLibConfig
import me.owdding.lib.events.FinishRepoLoadingEvent
import me.owdding.lib.events.MeowddingLibRegisterCommandsEvent
import me.owdding.lib.events.StartRepoLoadingEvent
import me.owdding.lib.generated.MeowddingLibCodecs
import me.owdding.lib.generated.MeowddingLibDevModules
import me.owdding.lib.generated.MeowddingLibModules
import me.owdding.lib.generated.MeowddingLibPostInitModules
import me.owdding.lib.generated.MeowddingLibPreInitModules
import me.owdding.lib.utils.mod.MeowddingMod
import me.owdding.lib.utils.sendWithPrefix
import me.owdding.lib.utils.unsafeCast
import me.owdding.repo.RemoteRepo
import org.spongepowered.asm.mixin.MixinEnvironment
import tech.thatgravyboat.skyblockapi.api.SkyBlockAPI
import tech.thatgravyboat.skyblockapi.api.events.base.Subscription
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterCommandsEvent
import tech.thatgravyboat.skyblockapi.api.events.misc.RegisterCommandsEvent.Companion.argument
import tech.thatgravyboat.skyblockapi.helpers.McClient
import tech.thatgravyboat.skyblockapi.utils.text.Text
import tech.thatgravyboat.skyblockapi.utils.text.TextBuilder.append
import tech.thatgravyboat.skyblockapi.utils.text.TextColor
import tech.thatgravyboat.skyblockapi.utils.text.TextStyle.color
import java.util.concurrent.CompletableFuture
import kotlin.reflect.KType

@Module
//~ if >= 26.4 'public' -> 'internal'
internal object MeowddingLib : MeowddingMod("meowdding-lib", loggerName = "MeowddingLib") {
    internal var repoGeneration: Int = 0
    private var notifyAboutRepoLoad = false
    private var branch = "main"

    private val configurator = Configurator(MOD_ID)
    internal lateinit var config: ResourcefulConfig

    init {
        if (McClient.isDev) { // Ensures all mixins always apply while in dev
            MixinEnvironment.getCurrentEnvironment().audit()
        }
        registerEvents(MeowddingLibPreInitModules.collected)
    }

    override fun onInitializeClient() {
        HiddenElementRenderer.register()
        config = MeowddingLibConfig.register(configurator)

        registerEvents(MeowddingLibModules.collected)
        if (McClient.isDev) registerEvents(MeowddingLibDevModules.collected)
        MeowddingConfigTranslationChecker.addModToWarn(MOD_ID)
    }

    override fun postInit() {
        loadRepo()
        registerEvents(MeowddingLibPostInitModules.collected)
    }

    override fun <T : Any> getCodec(type: KType): Codec<T> = MeowddingLibCodecs.getCodec(type).unsafeCast()

    //? if < 26.4 {
    /*@Deprecated("Use getCodec(KType) instead. This will be removed on 26.4")
    override fun <T : Any> getCodec(clazz: Class<T>): Codec<T> = MeowddingLibCodecs.getCodec(clazz).unsafeCast()
    *///?}

    private fun finishRepoLoadingEvent() = McClient.runNextTick {
        debug("Finished loading repo!")
        FinishRepoLoadingEvent.post(SkyBlockAPI.eventBus)
        repoGeneration++
        if (notifyAboutRepoLoad) {
            Text.of("Reloaded repo!", TextColor.PINK).sendWithPrefix()
            notifyAboutRepoLoad = false
        }
    }

    private fun loadRepo(branch: String = this.branch) {
        debug("Start loading repo")
        StartRepoLoadingEvent.post(SkyBlockAPI.eventBus)
        CompletableFuture.runAsync {
            RemoteRepo.initialize(McClient.config.resolveSibling("meowdding-repo-cache"), version = branch, callback = ::finishRepoLoadingEvent)
        }
    }

    @Subscription
    private fun onRegisterCommands(event: RegisterCommandsEvent) {
        MeowddingLibRegisterCommandsEvent(event).post(SkyBlockAPI.eventBus)
    }

    @Subscription
    internal fun command(event: MeowddingLibRegisterCommandsEvent) {
        event.registerWithCallback("config") {
            McClient.setScreenAsync { ResourcefulConfigScreen.getFactory(MeowddingLib.MOD_ID).apply(null) }
        }
        event.register("dev repo") {
            thenCallback("reload") {
                Text.of("Reloading Repo!", TextColor.GREEN).sendWithPrefix()
                RemoteRepo.invalidate()
                notifyAboutRepoLoad = true
                loadRepo()
            }
            thenCallback("branch branch", StringArgumentType.string()) {
                RemoteRepo.uninitialize()
                val previousBranch = branch
                branch = argument<String>("branch")
                Text.of("Switched branch from ") {
                    color = TextColor.GRAY
                    append(previousBranch, TextColor.GREEN)
                    append(" to ")
                    append(branch, TextColor.RED)
                    notifyAboutRepoLoad = true

                }.sendWithPrefix()
                loadRepo()
            }
            thenCallback("backup") {
                RemoteRepo.uninitialize()
                RemoteRepo.forceBackupRepo = !RemoteRepo.forceBackupRepo
                Text.of("Toggled backup repo to: ") {
                    color = TextColor.GRAY
                    if (RemoteRepo.forceBackupRepo) append("Enabled", TextColor.GREEN)
                    else append("Disabled", TextColor.RED)
                }.sendWithPrefix()
                notifyAboutRepoLoad = true
                loadRepo()
            }
            thenCallback("local") {
                RemoteRepo.uninitialize()
                RemoteRepo.forceLocalRepo = !RemoteRepo.forceLocalRepo
                Text.of("Toggled local repo to: ") {
                    color = TextColor.GRAY
                    if (RemoteRepo.forceLocalRepo) append("Enabled", TextColor.GREEN)
                    else append("Disabled", TextColor.RED)
                }.sendWithPrefix()
                notifyAboutRepoLoad = true
                loadRepo()
            }
        }
    }
}

@AutoCollect("PreInitModules")
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
internal annotation class PreInitModule

@AutoCollect("PostInitModules")
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
internal annotation class PostInitModule

@AutoCollect("DevModules")
@Target(AnnotationTarget.CLASS)
@Retention(AnnotationRetention.SOURCE)
internal annotation class DevModule
