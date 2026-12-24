package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import com.visuals.modules.ViewModel;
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
        ViewModel vm = ModuleManager.viewModel;
        if (vm == null || !vm.isEnabled()) return;
        boolean main = hand == Hand.MAIN_HAND;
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
