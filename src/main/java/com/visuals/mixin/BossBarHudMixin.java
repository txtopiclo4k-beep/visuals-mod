package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BossBarHud.class)
public class BossBarHudMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void visuals$boss(DrawContext context, CallbackInfo ci) {
        var nr = ModuleManager.noRender;
        if (nr != null && nr.isEnabled() && nr.bossBar.on()) ci.cancel();
    }
}
