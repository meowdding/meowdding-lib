package me.owdding.lib.displays.circle

import com.mojang.blaze3d.buffers.Std140Builder
import com.mojang.blaze3d.buffers.Std140SizeCalculator
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BindGroupLayout
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.renderpearl.api.pipeline.UniformType
import earth.terrarium.olympus.client.pipelines.uniforms.RenderPipelineUniforms
import earth.terrarium.olympus.client.pipelines.uniforms.RenderPipelineUniformsStorage
import me.owdding.lib.MeowddingLib.id
import me.owdding.lib.displays.circle.TexturedCirclePipeline.UNIFORM_NAME
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.DynamicGpuDataStorage
import net.minecraft.client.renderer.pipeline.RenderPipelines
import org.joml.Vector4f
import java.nio.ByteBuffer
import java.util.function.Supplier

//~ if >= 26.4 'public' -> 'internal'
internal data class TexturedCircleUniform(val uvs: Vector4f) : RenderPipelineUniforms {

    public constructor(u0: Float, v0: Float, u1: Float, v1: Float) : this(Vector4f(u0, v0, u1, v1))

    override fun name(): String = UNIFORM_NAME
    override fun write(byteBuffer: ByteBuffer) {
        Std140Builder.intoBuffer(byteBuffer).putVec4(uvs).get()
    }
}

//~ if >= 26.4 'public' -> 'internal'
internal object TexturedCirclePipeline {

    public const val UNIFORM_NAME: String = "MLibTexturedCircleUniform"
    public val UNIFORM_STORAGE: Supplier<DynamicGpuDataStorage<TexturedCircleUniform>> =
        RenderPipelineUniformsStorage.register("Meowdding Textured Circle UBO", 2, Std140SizeCalculator().putVec4())

    public val PIPELINE: RenderPipeline =
        RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)

            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
            .withPrimitiveTopology(PrimitiveTopology.QUADS)


            .withVertexShader("core/position_tex_color")
            .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_TEX_COLOR)

            .withLocation(id("circle_tex"))
            .withFragmentShader(id("core/circle_tex"))
            .withCull(false)
            .withBindGroupLayout(BindGroupLayout.builder().withUniform(UNIFORM_NAME, UniformType.UNIFORM_BUFFER).build())
            .build()
}
