import com.github.javaparser.printer.concretesyntaxmodel.CsmElement.string
import com.sun.org.apache.xpath.internal.XPathAPI.eval
import dev.kikugie.stonecutter.build.config.ReplacementContainer
import org.gradle.api.publish.internal.component.DefaultAdhocSoftwareComponent
import org.gradle.kotlin.dsl.support.serviceOf

plugins {
    id("dev.kikugie.stonecutter")
    id("net.fabricmc.fabric-loom-remap") version "1.19-SNAPSHOT" apply false
    id("net.fabricmc.fabric-loom") version "1.19-SNAPSHOT" apply false
    kotlin("jvm") apply false
    `maven-publish`
}

stonecutter active "26.4"

fun Project.isDummy(): Boolean = buildscript.sourceFile?.name == "dummy.gradle.kts"

stonecutter.versions.forEach {
    val project = project(it.project)
    if (!project.isDummy()) return@forEach
    project.tasks.configureEach {
        if (this.group == "stonecutter-impl") return@configureEach
        enabled = false
    }
}

stonecutter parameters {
    swaps["mod_version"] = "\"" + property("version") + "\";"
    swaps["minecraft"] = "\"" + node.metadata.version + "\";"

    Replacements.read(project).replacements.forEach { (name, replacement) ->
        when (replacement) {
            is StringReplacement  -> replacements.string {
                if (replacement.named) {
                    id = name
                }
                direction = eval(current.version, replacement.condition)
                replace(replacement.from, replacement.to)
            }

            is RegexReplacement -> replacements.regex {
                if (replacement.named) {
                    id = name
                }
                direction = eval(current.version, replacement.condition)
                replace(
                    replacement.regex to replacement.to,
                    replacement.reverseRegex to replacement.reverse
                )
            }
        }
    }

    fun ReplacementContainer.StringReplacementSpec.rename(
        from: String,
        to: String,
        prefix: String? = null
    ) {
        val prefix = prefix?.plus(".") ?: ""
        replace("import $prefix$from;", "import $prefix$to;")
        replace("import $prefix$from as ${to.substringAfterLast('.')}", "import $prefix$to")
    }
    fun ReplacementContainer.StringReplacementSpec.move(
        from: String,
        to: String,
        prefix: String? = null
    ) {
        val prefix = prefix?.plus(".") ?: ""
        replace("$prefix$from".replace('/', '.'), "$prefix$to".replace('/', '.'))
        replace("$prefix$from".replace('.', '/'), "$prefix$to".replace('.', '/'))
    }

    class PackageMover(val fromPackage: String, val toPackage: String) {
        fun ReplacementContainer.StringReplacementSpec.moveRelative(vararg names: String) {
            names.forEach { name ->
                move("$fromPackage.$name", "$toPackage.$name")
            }
        }
        fun ReplacementContainer.StringReplacementSpec.move(vararg relatives: Pair<String, String>) {
            relatives.forEach { (old, new) ->
                move("$fromPackage.$old", "$toPackage.$new")
            }
        }
        fun ReplacementContainer.StringReplacementSpec.moveAndRename(vararg relatives: Pair<String, String>) {
            relatives.forEach { (old, new) ->
                rename("$fromPackage.$old", "$toPackage.$new")
            }
        }
    }

    fun movePackage(
        from: String,
        to: String,
        callback: PackageMover.() -> Unit
    ) = PackageMover(from, to).callback()

    val minecraft = "net.minecraft"
    val blaze3d = "com.mojang.blaze3d"
    val renderpearl = "com.mojang.renderpearl.api"


    replacements {
        string(current.version == "26.3") {
            move("$blaze3d.pipeline.RenderPipeline", "$renderpearl.pipeline.RenderPipeline")
            move("$blaze3d.vertex.VertexFormat", "$renderpearl.vertex.VertexFormat")
        }

        string(current.parsed > "26.2") {
            rename("EnderMan", "Enderman", "$minecraft.world.entity.monster")
            rename("DynamicUniformStorage", "DynamicGpuDataStorage", "$minecraft.client.renderer")
            move("me.owdding.lib.platform.screens.*", "net.minecraft.client.input.*")

            move("me.owdding.lib.platform.screens.BaseParentWidget", "earth.terrarium.olympus.client.components.base.BaseParentWidget")

            movePackage(blaze3d, renderpearl) {
                moveRelative(
                    "GpuFormat",
                    "buffers.GpuBuffer",
                    "buffers.GpuBufferSlice",
                    "pipeline.BindGroupLayout",
                    "pipeline.BlendFunction",
                    "pipeline.ColorTargetState",
                    "pipeline.DepthStencilState",
                    "textures.FilterMode",
                    "textures.GpuTexture",
                    "textures.GpuTextureView",
                )
                move(
                    "systems.RenderPass" to "commands.RenderPass",
                    "systems.GpuDevice" to "device.GpuDevice",
                    "platform.CompareOp" to "pipeline.CompareOp",
                    "IndexType" to "pipeline.IndexType",
                    "PrimitiveTopology" to "pipeline.PrimitiveTopology",
                    "shaders.UniformType" to "pipeline.UniformType",
                )
            }

            rename("PipelineRenderer", "PipelineSubmit", "earth.terrarium.olympus.client.pipelines.renderer")
        }

        string(current.parsed >= "26.4", "gui_extraction") {
            listOf("graphics", "guiGraphics").forEach { graphics ->
                listOf("extractRenderState", "extractBackground", "extractWidgetRenderState", "extractContents").forEach { method ->
                    replace(
                        "override fun $method($graphics: GuiGraphicsExtractor, mouseX: Int, mouseY: Int, partialTicks: Float)",
                        "override fun $method($graphics: GuiGraphicsExtractor)",
                    )
                    replace("$method($graphics, mouseX, mouseY, partialTicks)", "$method($graphics)")
                }
                replace("this, $graphics, mouseX, mouseY", "this, $graphics, $graphics.mouseX(), $graphics.mouseY()")
                replace("{ $graphics, a ->", "{ $graphics ->")
                replace("extractDeferredElements(mouseX, mouseY, partialTicks)", "extractDeferredElements()")
                replace(
                    "GuiGraphicsExtractor $graphics, int mouseX, int mouseY, float partialTicks, CallbackInfo",
                    "GuiGraphicsExtractor $graphics, CallbackInfo",
                )
                replace("GuiGraphicsExtractor $graphics, Slot slot, int x, int y, CallbackInfo", "GuiGraphicsExtractor $graphics, Slot slot, CallbackInfo")
            }
        }

        string(current.parsed >= "26.4") {
            replace("net.minecraft.commands.SharedSuggestionProvider", "net.minecraft.commands.suggestions.SuggestionContext")
            replace("SharedSuggestionProvider", "SuggestionContext")
            move("$minecraft.client.renderer.RenderPipelines", "$minecraft.client.renderer.pipeline.RenderPipelines")
        }
    }
}
evaluationDependsOnChildren()

//<editor-fold desc="Publishing setup">
val componentFactory = project.serviceOf<SoftwareComponentFactory>()
val sbapiComponent = componentFactory.adhoc("sbapi")
val minecraftVersionAttribute = Attribute.of("net.minecraft.version", String::class.java)
val remappedAttribute = Attribute.of("net.fabricmc.remapped", String::class.java)

stonecutter.versions.forEach { (project, version) ->
    val gradleFriendlyVersion = version.replace(".", "")
    val project = project(project)

    // we don't want to publish the dummy version
    if (project.isDummy()) return@forEach

    val java = project.components.getByName<DefaultAdhocSoftwareComponent>("java")
    java.usages.forEach { context ->
        val config = configurations.create(gradleFriendlyVersion + "_" + context.name) {
            isCanBeResolved = false
            isCanBeConsumed = true

            attributes.addAllLater(context.attributes)
            outgoing.artifacts.addAll(context.artifacts)
            dependencies.addAll( context.dependencies)
            dependencyConstraints.addAll(context.dependencyConstraints)


            outgoing.capability("me.owdding.meowdding-lib:meowdding-lib-$version:${rootProject.version}")
            outgoing.capability("me.owdding.meowdding-lib:meowdding-lib:${rootProject.version}")
        }
        sbapiComponent.addVariantsFromConfiguration(config) {
            mapToOptional()
        }
    }
}

publishing {
    publications {
        create("meowdding-lib", MavenPublication::class.java) {
            from(sbapiComponent)
            pom {
                name.set("MeowddingLib")
                url.set("https://github.com/meowdding/meowdding-lib")

                scm {
                    connection.set("git:https://github.com/meowdding/meowdding-lib.git")
                    developerConnection.set("git:https://github.com/meowdding/meowdding-lib.git")
                    url.set("https://github.com/meowdding/meowdding-lib")
                }
            }
        }
    }
    repositories {
        maven {
            setUrl("https://maven.teamresourceful.com/repository/thatgravyboat/")
            credentials {
                username = System.getenv("MAVEN_USER") ?: providers.gradleProperty("maven_username").orNull
                password = System.getenv("MAVEN_PASS") ?: providers.gradleProperty("maven_password").orNull
            }
        }
    }
}
//</editor-fold>
