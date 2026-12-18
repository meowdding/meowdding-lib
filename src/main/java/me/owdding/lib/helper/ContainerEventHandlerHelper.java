package me.owdding.lib.helper;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public interface ContainerEventHandlerHelper {
    void meowddinglib$mouseScrolled(double x, double y, double scrollX, double scrollY, CallbackInfoReturnable<Boolean> cir);
}
