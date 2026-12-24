package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import com.visuals.modules.Animations;
import com.visuals.modules.ViewModel;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemRendererMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void visuals$viewModelPush(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                       float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                       VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.push();
        boolean main = hand == Hand.MAIN_HAND;
        Animations an = ModuleManager.animations;
        if (an != null && an.isEnabled() && swingProgress > 0 && (main || an.offhand.on()) && !item.isEmpty()) {
            float sp = swingProgress, k = an.strength.f();
            float sin = MathHelper.sin(MathHelper.sqrt(sp) * MathHelper.PI);
            float side = main ? 1 : -1;
            switch (an.mode.get()) {
                case "Вращение" -> matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-360f * sp * k * side));
                case "Укол" -> matrices.translate(0, 0, -0.35f * sin * k);
                case "Слайд" -> {
                    matrices.translate(-0.12f * sin * k * side, 0.08f * sin * k, 0);
                    matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(25f * sin * k * side));
                }
                case "Рубка" -> matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-50f * sin * k));
                default -> {
                    matrices.translate(0, -0.1f * sin * k, 0);
                    matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-20f * sin * k));
                }
            }
        }
        ViewModel vm = ModuleManager.viewModel;
        if (vm == null || !vm.isEnabled()) return;
        matrices.translate(main ? vm.mainX.f() : vm.offX.f(), main ? vm.mainY.f() : vm.offY.f(), main ? vm.mainZ.f() : vm.offZ.f());
        float s = main ? vm.mainScale.f() : vm.offScale.f();
        matrices.scale(s, s, s);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void visuals$viewModelPop(AbstractClientPlayerEntity player, float tickProgress, float pitch, Hand hand,
                                      float swingProgress, ItemStack item, float equipProgress, MatrixStack matrices,
                                      VertexConsumerProvider vertexConsumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
