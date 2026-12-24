package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void visuals$hurtCam(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (ModuleManager.noRender != null && ModuleManager.noRender.isEnabled() && ModuleManager.noRender.hurtCam.on()) ci.cancel();
    }
}
