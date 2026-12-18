package me.owdding.lib.mixins;

//? if <26.4 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import me.owdding.lib.accessor.FontPipelineHolder;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.state.gui.GuiTextRenderState;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(GuiTextRenderState.class)
public class GuiTextRenderStateMixin {

    @WrapMethod(method = "ensurePrepared")
    private Font.PreparedText ensurePrepared(Operation<Font.PreparedText> original) {
        var holder = FontPipelineHolder.getHolder(this);
        if (holder != null) {
            var pipeline = FontPipelineHolder.ACTIVE_PIPELINE;

            var previous = pipeline.get();
            var next = holder.meowddinglib$getPipeline();

            var changed = previous != next;
            if (changed) pipeline.set(next);

            var result = original.call();
            if (changed) pipeline.set(previous);

            return result;
        }
        return original.call();
    }
}*///?}
