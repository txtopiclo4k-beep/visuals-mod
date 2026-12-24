package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
    @Unique private static boolean visuals$inner;

    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
    private void visuals$look(double dx, double dy, CallbackInfo ci) {
        if ((Object) this != MinecraftClient.getInstance().player || visuals$inner) return;
        var fl = ModuleManager.freelook;
        if (fl != null && fl.active) {
            fl.look(dx, dy);
            ci.cancel();
            return;
        }
        var z = ModuleManager.zoom;
        if (z != null && z.isEnabled() && z.held && z.sensitivity.on()) {
            float f = z.factor();
            if (f < 0.99f) {
                visuals$inner = true;
                ((Entity) (Object) this).changeLookDirection(dx * f, dy * f);
                visuals$inner = false;
                ci.cancel();
            }
        }
    }
}
