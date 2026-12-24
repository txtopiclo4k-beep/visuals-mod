package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void visuals$rain(float delta, CallbackInfoReturnable<Float> cir) {
        if (((World) (Object) this).isClient() && ModuleManager.noWeather != null && ModuleManager.noWeather.isEnabled()) cir.setReturnValue(0f);
    }

    @Inject(method = "getThunderGradient", at = @At("HEAD"), cancellable = true)
    private void visuals$thunder(float delta, CallbackInfoReturnable<Float> cir) {
        if (((World) (Object) this).isClient() && ModuleManager.noWeather != null && ModuleManager.noWeather.isEnabled()) cir.setReturnValue(0f);
    }
}
