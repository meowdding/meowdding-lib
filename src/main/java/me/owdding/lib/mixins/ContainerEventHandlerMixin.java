package me.owdding.lib.mixins;

import me.owdding.lib.helper.ContainerEventHandlerHelper;
import me.owdding.lib.layouts.ContainerBypass;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ContainerEventHandler.class)
public interface ContainerEventHandlerMixin {
    @Inject(method = "mouseScrolled", at = @At("TAIL"), cancellable = true)
    default void meowddinglib$mouseScrolled(double x, double y, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (this instanceof ContainerEventHandlerHelper helper) {
            helper.meowddinglib$mouseScrolled(x, y, scrollX, scrollY, cir);
        }
    }

}

@Mixin(AbstractContainerScreen.class)
abstract class AbstractContainerScreenMixin extends Screen implements ContainerEventHandlerHelper {

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Override
    public void meowddinglib$mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) return;

        boolean handled = this.getChildAt(mouseX, mouseY)
            .filter((listener) -> listener instanceof ContainerBypass)
            .filter((guiEventListener) -> guiEventListener.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
            .isPresent();

        if (handled) {
            cir.setReturnValue(true);
        }
    }
}
