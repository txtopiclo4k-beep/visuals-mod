package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientWorld.Properties.class)
public class ClientWorldPropertiesMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void visuals$time(CallbackInfoReturnable<Long> cir) {
        if (ModuleManager.timeChanger != null && ModuleManager.timeChanger.isEnabled()) cir.setReturnValue(ModuleManager.timeChanger.time.get().longValue());
    }
}
