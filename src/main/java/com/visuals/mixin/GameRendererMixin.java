package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void visuals$hurtCam(MatrixStack matrices, float tickProgress, CallbackInfo ci) {
        if (ModuleManager.noRender != null && ModuleManager.noRender.isEnabled() && ModuleManager.noRender.hurtCam.on()) ci.cancel();
    }

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void visuals$zoom(Camera camera, float tickProgress, boolean changingFov, CallbackInfoReturnable<Float> cir) {
        if (ModuleManager.zoom == null) return;
        float f = ModuleManager.zoom.factor();
        if (f != 1f) cir.setReturnValue(cir.getReturnValue() * f);
    }

    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
    private void visuals$totem(ItemStack stack, CallbackInfo ci) {
        if (ModuleManager.noRender != null && ModuleManager.noRender.isEnabled() && ModuleManager.noRender.totem.on()
                && stack.isOf(Items.TOTEM_OF_UNDYING)) ci.cancel();
    }
}
