package me.owdding.lib.compat

import com.mojang.blaze3d.pipeline.RenderPipeline
import me.owdding.ktmodules.Module
import me.owdding.lib.rendering.world.RenderTypes
import me.owdding.lib.utils.KnownMods
import net.irisshaders.iris.api.v0.IrisApi
import net.irisshaders.iris.api.v0.IrisProgram
import net.minecraft.client.renderer.rendertype.RenderType

public interface IrisCompatability {
    public fun registerPipeline(renderPipeline: RenderPipeline, shaderType: IrisShaderType) {}

    public fun registerRenderType(renderPipeline: RenderType, shaderType: IrisShaderType) {
        //? if >= 26.4 {
        registerPipeline(renderPipeline.nonOitPipeline, shaderType)
        //?} else
        //registerPipeline(renderPipeline.pipeline(), shaderType)
    }

    @Module
    public companion object : IrisCompatability by resolve() {
        init {
            registerRenderType(RenderTypes.BLOCK_FILL_TRIANGLE_THROUGH_WALLS, IrisShaderType.BASIC)
            registerRenderType(RenderTypes.BLOCK_FILL_QUAD, IrisShaderType.BASIC)
            registerRenderType(RenderTypes.DEBUG_FILLED_BOX, IrisShaderType.BASIC)
        }
    }
}

public enum class IrisShaderType {
    LINES,
    BASIC,
    TEXTURED,
    TRANSLUCENT,
    ARMOR_GLINT,
    BLOCK,
    BLOCK_TRANSLUCENT,
    BEACON_BEAM,
}

internal object IrisCompatNoOp : IrisCompatability

internal fun resolve(): IrisCompatability = if (KnownMods.IRIS.installed) IrisCompatImpl else IrisCompatNoOp

internal object IrisCompatImpl : IrisCompatability {
    private val instance by lazy { IrisApi.getInstance() }

    override fun registerPipeline(renderPipeline: RenderPipeline, shaderType: IrisShaderType) {
        val type = when (shaderType) {
            IrisShaderType.BASIC -> IrisProgram.BASIC
            IrisShaderType.LINES -> IrisProgram.LINES
            IrisShaderType.TEXTURED -> IrisProgram.TEXTURED
            IrisShaderType.TRANSLUCENT -> IrisProgram.TRANSLUCENT
            IrisShaderType.ARMOR_GLINT -> IrisProgram.ARMOR_GLINT
            IrisShaderType.BLOCK -> IrisProgram.BLOCK
            IrisShaderType.BLOCK_TRANSLUCENT -> IrisProgram.BLOCK_TRANSLUCENT
            IrisShaderType.BEACON_BEAM -> IrisProgram.BEACON_BEAM
        }
        instance.assignPipeline(renderPipeline, type)
    }
}
