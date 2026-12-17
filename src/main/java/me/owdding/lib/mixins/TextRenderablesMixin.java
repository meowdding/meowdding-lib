package me.owdding.lib.mixins;

//? if <26.4 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import me.owdding.lib.accessor.FontPipelineHolder;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.GlyphRenderTypes;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = {
    "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$GlyphInstance",
    "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$EffectInstance",
})
public class TextRenderablesMixin {

    @WrapMethod(method = "guiPipeline")
    private RenderPipeline meowddinglib$usePipeline(Operation<RenderPipeline> original) {
        var holder = FontPipelineHolder.getHolder(this);
        var pipeline = holder != null ? holder.meowddinglib$getPipeline() : null;
        if (pipeline == null) {
            return original.call();
        }
        //~ if >= 26.3 ');' -> ').getFirst();'
        return pipeline.getPipelines(null, false).getFirst();
    }

    @SuppressWarnings("ConstantValue")
    @WrapOperation(
        method = "renderType",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/font/GlyphRenderTypes;select(Lnet/minecraft/client/gui/Font$DisplayMode;)Lnet/minecraft/client/renderer/rendertype/RenderType;")
    )
    private RenderType meowddinglib$usePipeline(GlyphRenderTypes instance, Font.DisplayMode displayMode, Operation<RenderType> original) {
        var holder = FontPipelineHolder.getHolder(this);
        var pipeline = holder != null ? holder.meowddinglib$getPipeline() : null;

        if (((Object) instance) instanceof FontPipelineHolder.FontPipelineCreator typeHolder && pipeline != null) {
            var rendertype = typeHolder.meowddinglib$createType(pipeline, displayMode);
            if (rendertype != null) {
                return rendertype;
            }
        }
        return original.call(instance, displayMode);
    }
}//?}
