package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import com.visuals.modules.NoRender;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    private static NoRender visuals$nr() {
        NoRender nr = ModuleManager.noRender;
        return nr != null && nr.isEnabled() ? nr : null;
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void visuals$crosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (ModuleManager.crosshair != null && ModuleManager.crosshair.isEnabled()) ci.cancel();
    }

    @Inject(method = "renderStatusEffectOverlay", at = @At("HEAD"), cancellable = true)
    private void visuals$effects(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.effectIcons.on()) ci.cancel();
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void visuals$pumpkin(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.pumpkin.on() && texture.getPath().contains("pumpkin")) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void visuals$vignette(DrawContext context, Entity entity, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.vignette.on()) ci.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void visuals$portal(DrawContext context, float nauseaStrength, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.portal.on()) ci.cancel();
    }

    @Inject(method = "renderNauseaOverlay", at = @At("HEAD"), cancellable = true)
    private void visuals$nausea(DrawContext context, float nauseaStrength, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.nausea.on()) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V", at = @At("HEAD"), cancellable = true)
    private void visuals$scoreboard(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        NoRender nr = visuals$nr();
        if (nr != null && nr.scoreboard.on()) ci.cancel();
    }
}
