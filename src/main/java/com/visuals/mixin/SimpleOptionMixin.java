package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SimpleOption.class)
public class SimpleOptionMixin {
    @Inject(method = "getValue", at = @At("HEAD"), cancellable = true)
    private void visuals$gamma(CallbackInfoReturnable<Object> cir) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.options == null) return;
        var rf = ModuleManager.renderFix;
        if (rf != null && rf.isEnabled() && rf.noClouds.on() && (Object) this == mc.options.getCloudRenderMode()) {
            cir.setReturnValue(net.minecraft.client.option.CloudRenderMode.OFF);
            return;
        }
        var o = ModuleManager.optimization;
        if (o != null && o.isEnabled()) {
            Object self = this;
            if (o.noShadows.on() && self == mc.options.getEntityShadows()) { cir.setReturnValue(false); return; }
            if (o.noBiomeBlend.on() && self == mc.options.getBiomeBlendRadius()) { cir.setReturnValue(0); return; }
            if (self == mc.options.getParticles()) {
                String m = o.particles.get();
                if (m.equals("Меньше")) { cir.setReturnValue(net.minecraft.particle.ParticlesMode.DECREASED); return; }
                if (m.equals("Минимум")) { cir.setReturnValue(net.minecraft.particle.ParticlesMode.MINIMAL); return; }
            }
        }
        var fb = ModuleManager.fullbright;
        if (fb == null || !fb.isEnabled()) return;
        if ((Object) this == mc.options.getGamma()) cir.setReturnValue(fb.gamma.get());
    }
}
