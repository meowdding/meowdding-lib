package me.owdding.lib.displays.circle

import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.blaze3d.vertex.PoseStack
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import earth.terrarium.olympus.client.pipelines.renderer.PipelineSubmit
import earth.terrarium.olympus.client.utils.TextureUtils
import me.owdding.lib.rendering.MeowddingPipState
import net.minecraft.client.gui.navigation.ScreenRectangle
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer
import net.minecraft.client.renderer.SubmitNodeCollector
import net.minecraft.data.AtlasIds
import net.minecraft.resources.Identifier
import org.joml.Matrix3x2f
import tech.thatgravyboat.skyblockapi.helpers.McClient
import java.util.function.Supplier
import com.mojang.blaze3d.vertex.BufferBuilder
import com.mojang.blaze3d.vertex.ByteBufferBuilder

//~ if >= 26.4 'public' -> 'internal'
internal class TexturedCircleRenderer : PictureInPictureRenderer<TexturedCircleState>() {

    override fun getRenderStateClass(): Class<TexturedCircleState> = TexturedCircleState::class.java

    override fun renderToTexture(state: TexturedCircleState, poseStack: PoseStack, submitNodeCollector: SubmitNodeCollector) {
        val bounds = state.bounds

        val scale = McClient.window.guiScale.toFloat()
        val scaledWidth = bounds.width * scale
        val scaledHeight = bounds.height * scale

        val sprite = McClient.self.atlasManager.getAtlasOrThrow(AtlasIds.GUI).getSprite(state.texture)

        val texture = TextureUtils.single(sprite.atlasLocation())

        //? if 26.2 {
        /*ByteBufferBuilder.exactlySized(DefaultVertexFormat.POSITION_TEX_COLOR.vertexSize * 4).use {
            val bufferBuilder = BufferBuilder(it, PrimitiveTopology.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR)
        *///? }

        //? if >= 26.3 {

        PipelineSubmit.builder(TexturedCirclePipeline.PIPELINE)
            .vertices(DefaultVertexFormat.POSITION_TEX_COLOR, PrimitiveTopology.QUADS) { bufferBuilder ->

        //? }

                bufferBuilder.addVertex(0f, 0f, 0f).setUv(-1f, -1f).setColor(-1)
                bufferBuilder.addVertex(0f, scaledHeight, 0f).setUv(-1f, 1f).setColor(-1)
                bufferBuilder.addVertex(scaledWidth, scaledHeight, 0f).setUv(1f, 1f).setColor(-1)
                bufferBuilder.addVertex(scaledWidth, 0f, 0f).setUv(1f, -1f).setColor(-1)

                //? if >= 26.3
            }
            //? if < 26.3
            //PipelineSubmit.builder(TexturedCirclePipeline.PIPELINE, bufferBuilder.buildOrThrow())

            .textures(texture)
            .uniform(TexturedCirclePipeline.UNIFORM_STORAGE, TexturedCircleUniform(sprite.u0, sprite.u1, sprite.v0, sprite.v1))
            .color(-1)
            //~ if >= 26.3 'draw(' -> 'submit(submitNodeCollector'
            .submit(submitNodeCollector)

        //? if 26.2
        //}
    }

    override fun getTextureLabel(): String = "meowdding_lib_textured_circle"

}

//~ if >= 26.4 'public' -> 'internal'
internal data class TexturedCircleState(
    override val bounds: ScreenRectangle,
    override val scissorArea: ScreenRectangle?,
    override val pose: Matrix3x2f,
    val texture: Identifier,
) : MeowddingPipState<TexturedCircleState>() {
    override fun getFactory(): Supplier<PictureInPictureRenderer<TexturedCircleState>> = Supplier { TexturedCircleRenderer() }

    override val shrinkToScissor: Boolean
        get() = false

    override val x0: Int = bounds.left()
    override val x1: Int = bounds.right()
    override val y0: Int = bounds.top()
    override val y1: Int = bounds.bottom()
}
