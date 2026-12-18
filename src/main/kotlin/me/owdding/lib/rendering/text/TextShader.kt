package me.owdding.lib.rendering.text

//? if < 26.4 {
/*import com.mojang.blaze3d.pipeline.RenderPipeline
import net.minecraft.client.gui.Font
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType
import net.minecraft.network.chat.MutableComponent
import net.minecraft.network.chat.Style
import net.minecraft.resources.Identifier
import net.minecraft.util.Util

//? if >= 26.3
import net.minecraft.client.renderer.oit.OitPipelineSet

@Deprecated("Replaced with MeowddingChroma")
public data class TextShaderInfo(val pipeline: PipelineResult, val texture: Identifier, val displayMode: Font.DisplayMode, val grayScale: Boolean)

@Deprecated("Replaced with MeowddingChroma")
//~ if >= 26.4 'public' -> 'internal'
internal val TEXT_RENDER_TYPE_CACHE: (TextShaderInfo) -> RenderType = Util.memoize<TextShaderInfo, RenderType> {
    RenderType.create(
        "meowddinglib/font_shader",
        //~ if >= 26.3 'pipeline' -> 'pipeline.first'
        RenderSetup.builder(it.pipeline.first)
            //? if >= 26.3 {
            .apply {
                setOitPipelines(it.pipeline.second ?: return@apply)
            }
            //? }
            .useLightmap()
            .sortOnUpload()
            .withTexture("Sampler0", it.texture)
            .createRenderSetup(),
    )
}::apply

@Deprecated("Replaced with MeowddingChroma")
public fun createTextRenderType(
    shader: TextShader,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(TextShaderInfo(shader.getPipelines(mode, grayScale), location, mode, grayScale))
}

//? if < 26.3 {
/*@Deprecated("Replaced with MeowddingChroma")
public fun createTextRenderType(
    pipeline: RenderPipeline,
    location: Identifier,
    mode: Font.DisplayMode,
    grayScale: Boolean,
): RenderType {
    return TEXT_RENDER_TYPE_CACHE(TextShaderInfo(pipeline, location, mode, grayScale))
}
*///? }

@Deprecated("Replaced with MeowddingChroma")
public fun Style.textShader(): TextShader? {
    return this.`meowddinglib$getTextShader`()
}

@Deprecated("Replaced with MeowddingChroma")
public fun Style.withTextShader(shader: TextShader?): Style {
    return this.`meowddinglib$withTextShader`(shader) ?: this
}

@Deprecated("Replaced with MeowddingChroma")
public var MutableComponent.textShader: TextShader?
    get() = this.style.textShader()
    set(value) {
        this.withStyle(style.withTextShader(value))
    }

//? if < 26.3
//public typealias PipelineResult = RenderPipeline
//? if >= 26.3
public typealias PipelineResult = Pair<RenderPipeline, OitPipelineSet?>

@Deprecated("Replaced with MeowddingChroma")
public interface TextShader {

    public val id: Identifier

    public val pipeline: (Font.DisplayMode?, Boolean) -> PipelineResult

    public val useWhite: Boolean get() = true
    public val hasShadow: Boolean? get() = null

    //? if < 26.3 {
    /*public fun getPipeline(mode: Font.DisplayMode?, grayScale: Boolean): RenderPipeline = getPipelines(mode, grayScale)
    *///?}
    public fun getPipelines(mode: Font.DisplayMode?, grayScale: Boolean): PipelineResult = pipeline(mode, grayScale)

    public fun getRenderType(
        location: Identifier,
    ): RenderType = getRenderType(location, Font.DisplayMode.NORMAL, false)

    public fun getRenderType(
        location: Identifier,
        mode: Font.DisplayMode,
        grayScale: Boolean,
    ): RenderType {
        return createTextRenderType(this, location, mode, grayScale)
    }
}*///?}
