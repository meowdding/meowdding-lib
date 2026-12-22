package me.owdding.lib.rendering.world

import com.mojang.blaze3d.pipeline.RenderPipeline
import com.mojang.blaze3d.vertex.DefaultVertexFormat
import com.mojang.renderpearl.api.pipeline.BlendFunction
import com.mojang.renderpearl.api.pipeline.ColorTargetState
import com.mojang.renderpearl.api.pipeline.CompareOp
import com.mojang.renderpearl.api.pipeline.DepthStencilState
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology
import net.minecraft.client.renderer.BindGroupLayouts
import net.minecraft.client.renderer.pipeline.RenderPipelines
import net.minecraft.client.renderer.rendertype.LayeringTransform
import net.minecraft.client.renderer.rendertype.RenderSetup
import net.minecraft.client.renderer.rendertype.RenderType

//? if 26.3
//import net.minecraft.client.renderer.oit.OitPipelineSet

public object RenderTypes {

    //~ if >= 26.4 'DEBUG_FILLED_SNIPPET' -> 'GLOBALS_SNIPPET'
    private val blockFillTriangleThroughWalls
        //~ if >= 26.4 '=' -> 'get() ='
        get() = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withFragmentShader("core/position_color")
        .withVertexShader("core/position_color")
        .withCull(false)
        //? }

        .withLocation("pipeline/debug_filled_box")
        .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withDepthStencilState(DepthStencilState(CompareOp.ALWAYS_PASS, false));

    //? if 26.3 {
    /*public val blockFillTriangleThroughWallsOit: OitPipelineSet = RenderPipelines.register(OitPipelineSet.builder("meowddinglib/pipeline/debug_filled_box",
        RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLE_STRIP)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withDepthStencilState(DepthStencilState(CompareOp.ALWAYS_PASS, false))
        ).withoutDepthTest().build())
    *///? }

    public val BLOCK_FILL_TRIANGLE_THROUGH_WALLS: RenderType = RenderType.create(
        "mlib/filled_through_walls/triangle",
        //? if >= 26.4 {
        RenderSetup.builder {
            RenderPipelines.dynamicPipeline(it, "mlib/filled_through_walls/triangle") {
                RenderPipelines.finishDynamicPipeline(blockFillTriangleThroughWalls, "mlib/filled_through_walls/triangle", true, it) {
                    it.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                }
            }
        }
            //? } else
            //RenderSetup.builder(RenderPipelines.register(blockFillTriangleThroughWalls.build()))
            //? if 26.3
            //.setOitPipelines(blockFillTriangleThroughWallsOit)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup(),
    )

    //~ if >= 26.4 'DEBUG_FILLED_SNIPPET' -> 'GLOBALS_SNIPPET'
    private val blockFillQuad
        //~ if >= 26.4 '=' -> 'get() ='
        get() = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withFragmentShader("core/position_color")
        .withVertexShader("core/position_color")
        .withCull(false)
        //? }

        .withLocation("pipeline/debug_filled_box")
        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
        .withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, -1f, -10f))
    //? if 26.3 {
    /*public val blockFillQuadOit: OitPipelineSet = RenderPipelines.register(OitPipelineSet.builder("meowddinglib/pipeline/debug_filled_box_quad",
            RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withDepthStencilState(DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL, false, -1f, -10f))
    ).build())
    *///? }

    public val BLOCK_FILL_QUAD: RenderType = RenderType.create(
        "mlib/depth_block_fill/quad",
        //? if >= 26.4 {
        RenderSetup.builder {
            RenderPipelines.dynamicPipeline(it, "mlib/depth_block_fill/quad") {
                RenderPipelines.finishDynamicPipeline(blockFillQuad, "mlib/depth_block_fill/quad", true, it) {
                    it.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                }
            }
        }
            //? } else
            //RenderSetup.builder(RenderPipelines.register(blockFillQuad.build()))
            //? if 26.3
            //.setOitPipelines(blockFillQuadOit)
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING).createRenderSetup(),
    )

    //~ if >= 26.4 'DEBUG_FILLED_SNIPPET' -> 'GLOBALS_SNIPPET'
    private val debugFilledBox
        //~ if >= 26.4 '=' -> 'get() ='
        get() = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
        //? if >= 26.4 {
        .withBindGroupLayout(BindGroupLayouts.PROJECTION)
        .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
        .withFragmentShader("core/position_color")
        .withVertexShader("core/position_color")
        .withCull(false)
        //? }

        .withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withLocation("pipeline/debug_filled_box")

    //? if 26.3 {
    /*public val debugFilledBoxOit: OitPipelineSet = RenderPipelines.register(
        OitPipelineSet.builder(
            "meowddinglib/pipeline/debug_filled_box_quad",
            RenderPipeline.builder(RenderPipelines.OIT_DEBUG_FILLED_SNIPPET),
        ).build(),
    )*///? }

    public val DEBUG_FILLED_BOX: RenderType = RenderType.create(
        "mlib/debug_filled_box",
        //? if >= 26.4 {
        RenderSetup.builder {
            RenderPipelines.dynamicPipeline(it, "mlib/debug_filled_box") {
                RenderPipelines.finishDynamicPipeline(debugFilledBox, "mlib/debug_filled_box", true, it) {
                    it.withColorTargetState(ColorTargetState(BlendFunction.TRANSLUCENT))
                }
            }
        }
            //? } else
            //RenderSetup.builder(RenderPipelines.register(debugFilledBox.build()))
            //? if 26.3
            //.setOitPipelines(debugFilledBoxOit)
            .sortOnUpload()
            .setLayeringTransform(LayeringTransform.VIEW_OFFSET_Z_LAYERING)
            .createRenderSetup(),
    )
}
