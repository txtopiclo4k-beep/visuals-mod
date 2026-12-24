package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRenderer.class)
public class ProjectionFixMixin {
    @ModifyArg(method = "getBasicProjectionMatrix", at = @At(value = "INVOKE",
            target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;", remap = false), index = 2)
    private float visuals$near(float near) {
        var f = ModuleManager.renderFix;
        return f != null && f.isEnabled() ? Math.max(near, f.near.f()) : near;
    }

    @ModifyArg(method = "getBasicProjectionMatrix", at = @At(value = "INVOKE",
            target = "Lorg/joml/Matrix4f;perspective(FFFF)Lorg/joml/Matrix4f;", remap = false), index = 3)
    private float visuals$far(float far) {
        var f = ModuleManager.renderFix;
        return f != null && f.isEnabled() ? Math.max(96f, far * f.far.f()) : far;
    }
}
