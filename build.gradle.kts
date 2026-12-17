@file:OptIn(ExperimentalAbiValidation::class)

import com.google.devtools.ksp.gradle.KspExtension
import jdk.jfr.internal.JVM.exclude
import jdk.jfr.internal.JVM.include
import me.owdding.AutoMixinExtension
import net.fabricmc.loom.task.ValidateAccessWidenerTask
import org.gradle.plugins.ide.idea.model.IdeaModel
import org.jetbrains.kotlin.gradle.dsl.KotlinProjectExtension
import org.jetbrains.kotlin.gradle.dsl.abi.ExperimentalAbiValidation
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import java.lang.classfile.Attributes.module
import kotlin.io.path.Path
import kotlin.io.path.absolutePathString
import kotlin.io.path.createParentDirectories
import kotlin.io.path.readBytes
import kotlin.io.path.writeBytes

plugins {
    id("net.fabricmc.fabric-loom")
    kotlin("jvm")
    id("me.owdding.auto-mixins")
    id("com.google.devtools.ksp")
    id("versioned-catalogues")
    id("idea")
}

kotlin {
    abiValidation {
        filters {
            exclude {
                byNames.addAll(
                    "me.owdding.lib.accessor.**",
                    "me.owdding.lib.helper.**",
                    "me.owdding.lib.mixins.**",
                    "me.owdding.lib.internal.**,"
                )
            }
        }
    }
}

val mcVersion = stonecutter.current.version.replace(".", "")
val accessWidenerFile = rootProject.file("src/mlib.accesswidener")

repositories {
    fun scopedMaven(url: String, vararg paths: String) = maven(url) { content { paths.forEach(::includeGroupAndSubgroups) } }

    scopedMaven("https://pkgs.dev.azure.com/djtheredstoner/DevAuth/_packaging/public/maven/v1", "me.djtheredstoner")
    scopedMaven("https://repo.hypixel.net/repository/Hypixel", "net.hypixel")
    scopedMaven("https://maven.parchmentmc.org/", "org.parchmentmc")
    scopedMaven("https://api.modrinth.com/maven", "maven.modrinth")
    scopedMaven(
        "https://maven.teamresourceful.com/repository/maven-public/",
        "earth.terrarium",
        "com.teamresourceful",
        "tech.thatgravyboat",
        "me.owdding",
        "com.terraformersmc"
    )
    scopedMaven("https://maven.nucleoid.xyz/", "eu.pb4")
    scopedMaven(url = "https://maven.shedaniel.me/", "me.shedaniel", "dev.architectury")
    scopedMaven("https://maven.operationpotato.com/snapshots", "com.operationpotato")
    scopedMaven("https://maven.operationpotato.com/releases", "com.operationpotato")
    mavenCentral()
    mavenLocal()
}

val archiveName = "Meowdding-Lib"

tasks.named("checkKotlinAbi") { enabled = false }

tasks.named("build") {

    val files = tasks.named("jar").map { it.outputs.files }
    inputs.properties(
        "project_name" to project.name,
        "project_dir" to rootProject.projectDir.toPath().absolutePathString(),
        "mc_version" to stonecutter.current.version,
        "version" to project.version.toString(),
        "archive_name" to archiveName
    )

    doLast {
        val from = files.get().files.first().toPath()
        val projectDir = this.inputs.properties["project_dir"].toString()
        val version = this.inputs.properties["version"]
        val mcVersion = this.inputs.properties["mc_version"]
        val archiveName = this.inputs.properties["archive_name"]

        val targetFile = Path(projectDir).resolve("build/libs/${archiveName}-$version-${mcVersion}.jar")
        targetFile.createParentDirectories()
        targetFile.writeBytes(from.readBytes())
    }
}

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
}

tasks.withType<KotlinCompile>().configureEach {
    compilerOptions {
        optIn.addAll(
            "kotlin.time.ExperimentalTime",
            "kotlin.ExperimentalVersionOverloading",
            "kotlin.contracts.ExperimentalContracts",
        )
        freeCompilerArgs.addAll(
            // 0 (all cores) triggers a race condition in JvmIrCodegenFactory's parallel codegen on Kotlin 2.4.x,
            // leaving corrupt .class files that break subsequent incremental builds.
            // see: https://youtrack.jetbrains.com/issue/KT-85498/
            "-Xbackend-threads=1",
            "-Xcontext-sensitive-resolution",
            "-Xnullability-annotations=@org.jspecify.annotations:ignore",
            "-Xwarning-level=DEPRECATION:disabled",
            "-Xwarning-level=REDUNDANT_VISIBILITY_MODIFIER:disabled",
        )
        allWarningsAsErrors = true
        extraWarnings = true
    }
}

tasks.withType<ProcessResources>().configureEach {
    filteringCharset = "UTF-8"
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
    filesMatching(listOf("**/*.fsh", "**/*.vsh")) {
        // `#` is used for all versions, `!` is used for multiversioned imports
        filter { if (it.startsWith("//#moj_import") || it.startsWith("//!moj_import")) "#${it.substring(3)}" else it }
    }
    with(copySpec {
        from(rootProject.file("src/lang")).include("*.json").into("assets/meowdding-lib/lang")
    })
    with(copySpec {
        from(accessWidenerFile)
        rename { it.replace(".obf", "") }
    })
}

tasks.named<ProcessResources>("processResources") {
    val range = if (versionedCatalog.versions.has("minecraft.range")) {
        versionedCatalog.versions.get("minecraft.range").toString()
    } else {
        val start = versionedCatalog.versions.getOrFallback("minecraft.start", "minecraft")
        val end = versionedCatalog.versions.getOrFallback("minecraft.end", "minecraft")
        ">=$start <=$end"
    }

    val replacements = mapOf(
        "version" to project.version,
        "minecraft_range" to range,
        "fabric_lang_kotlin" to versionedCatalog.versions["fabric.language.kotlin"],
        "sbapi" to versionedCatalog.versions["skyblockapi"],
        "rlib" to versionedCatalog.versions["resourceful.lib"],
        "olympus" to versionedCatalog.versions["olympus"],
        "placeholder_api" to versionedCatalog.versions["placeholders"],
        "chroma" to versionedCatalog.versions["meowdding.chroma"],
    )
    inputs.properties(replacements)

    filesMatching("fabric.mod.json") {
        expand(replacements)
    }
}

(extensions.getByName("base") as BasePluginExtension).apply {
    archivesName = archiveName
}

tasks.withType<Jar> {
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

val javaVersion get() = 25

tasks.withType<JavaCompile>().configureEach {
    options.encoding = "UTF-8"
    options.release.set(javaVersion)
}


extensions.getByName<JavaPluginExtension>("java").apply {
    toolchain.languageVersion = JavaLanguageVersion.of(javaVersion)
    withSourcesJar()
}

afterEvaluate {
    extensions.getByName<KotlinProjectExtension>("kotlin").apply {
        jvmToolchain(javaVersion)
    }
}

extensions.getByType<KspExtension>().apply {
    arg("meowdding.project_name", "MeowddingLib")
    arg("meowdding.package", "me.owdding.lib.generated")
}

extensions.getByType<AutoMixinExtension>().apply {
    mixinPackage = "me.owdding.lib.mixins"
    projectName = "meowdding-lib"
}

extensions.getByType<IdeaModel>().apply {
    module {
        isDownloadJavadoc = true
        isDownloadSources = true

        excludeDirs.add(file("run"))
    }
}

kotlin {
    jvmToolchain(25)
    explicitApi()
}

java {
    targetCompatibility = JavaVersion.VERSION_25
    sourceCompatibility = JavaVersion.VERSION_21
}

dependencies {
    minecraft(versionedCatalog["minecraft"])

    implementation(versionedCatalog["fabric.api"])

    implementation(versionedCatalog["resourceful.config"])
    implementation(versionedCatalog["resourceful.lib"])
    includeImplementation(versionedCatalog["placeholders"])
    implementation(versionedCatalog["olympus"])
    include(versionedCatalog["meowdding.remote.repo"])
    api(versionedCatalog["meowdding.remote.repo"]) // makes it transitive -> consuming mods don't need to add a dependency on it
    implementation(versionedCatalog["resourceful.config.kotlin"])


    "api"(versionedCatalog["skyblockapi"]) {
        capabilities {
            requireCapability("tech.thatgravyboat:skyblock-api-${stonecutter.current.version}")
        }
    }

    api(versionedCatalog["meowdding.chroma"]) {
        capabilities { requireCapability("me.owdding:chroma-${stonecutter.current.version}") }
    }
    "include"(versionedCatalog["meowdding.chroma"]) {
        capabilities { requireCapability("me.owdding:chroma-${stonecutter.current.version}") }
    }


    includeImplementation(versionedCatalog["keval"])

    implementation(versionedCatalog["fabric.language.kotlin"])
    compileOnly(versionedCatalog["fabric.loader"])


    compileOnly(versionedCatalog["meowdding.ktmodules"])
    compileOnly(versionedCatalog["meowdding.ktcodecs"])

    ksp(versionedCatalog["meowdding.ktmodules"])
    ksp(versionedCatalog["meowdding.ktcodecs"])

    include(versionedCatalog["meowdding.patches"])
    includeImplementation(versionedCatalog["moulberry.mixinconstraints"])

    compileOnly(versionedCatalog["iris"])
    compileOnly(versionedCatalog["rei"])
    compileOnly(versionedCatalog["skyblock-item-list"])
}

fun DependencyHandlerScope.includeImplementation(dep: Any, transitive: Boolean = true) {
    include(dep)
    when {
        transitive -> api(dep)
        else -> implementation(dep)
    }
}

tasks.named<Jar>("jar") {
    archiveBaseName = archiveName
    archiveClassifier = "${stonecutter.current.version}-dev"
}

tasks.named<Jar>("sourcesJar") {
    archiveBaseName = archiveName
    archiveClassifier = "${stonecutter.current.version}-sources"
    duplicatesStrategy = DuplicatesStrategy.INCLUDE
}

idea {
    module {
        isDownloadJavadoc = true
        isDownloadSources = true

        excludeDirs.add(file("run"))
    }
}

loom {
    runConfigs["client"].apply {
        generateRunConfig = true
        runDirectory = project.file("../../run")
        jvmArguments.add("-Dfabric.modsFolder=${mcVersion}Mods")
    }

    if (accessWidenerFile.exists()) {
        accessWidenerPath.set(accessWidenerFile)
    }
}

tasks.withType<ValidateAccessWidenerTask> { enabled = false }

kotlin {
    compilerOptions {
        freeCompilerArgs.add("-Xrender-internal-diagnostic-names")
    }
    sourceSets.all {
        languageSettings {
            languageVersion = "2.5"
        }
    }
}

base {
    archivesName.set("$archiveName-${archivesName.get()}")
}
