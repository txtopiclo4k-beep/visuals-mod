package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.render.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Camera.class)
public abstract class CameraMixin {
    @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/Camera;setRotation(FF)V"))
    private void visuals$freelook(Camera camera, float yaw, float pitch) {
        var fl = ModuleManager.freelook;
        if (fl != null && fl.active) {
            ((CameraInvoker) camera).visuals$setRotation(fl.yaw, fl.pitch);
        } else {
            ((CameraInvoker) camera).visuals$setRotation(yaw, pitch);
        }
    }
}
