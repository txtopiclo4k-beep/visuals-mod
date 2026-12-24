package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
    @Inject(method = "getHandSwingDuration", at = @At("HEAD"), cancellable = true)
    private void visuals$swing(CallbackInfoReturnable<Integer> cir) {
        if (ModuleManager.swingSpeed == null || !ModuleManager.swingSpeed.isEnabled()) return;
        if ((Object) this == MinecraftClient.getInstance().player) cir.setReturnValue(ModuleManager.swingSpeed.duration.i());
    }
}
