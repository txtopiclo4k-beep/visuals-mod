package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import com.visuals.modules.CpsCounter;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void visuals$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        var z = ModuleManager.zoom;
        if (z != null && z.isEnabled() && z.held && z.scroll.on() && MinecraftClient.getInstance().currentScreen == null && vertical != 0) {
            z.onScroll(vertical);
            ci.cancel();
        }
    }

    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void visuals$click(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action == 1 && MinecraftClient.getInstance().currentScreen == null) CpsCounter.click(button);
    }
}
