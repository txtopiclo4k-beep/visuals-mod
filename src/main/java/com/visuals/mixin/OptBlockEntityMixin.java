package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.block.entity.BlockEntityRenderDispatcher;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlockEntityRenderDispatcher.class)
public class OptBlockEntityMixin {
    @Inject(method = "render(Lnet/minecraft/block/entity/BlockEntity;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), cancellable = true)
    private void visuals$cull(BlockEntity be, float tickProgress, MatrixStack matrices, VertexConsumerProvider vcp, CallbackInfo ci) {
        var o = ModuleManager.optimization;
        if (o == null || !o.isEnabled()) return;
        var camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        Vec3d cam = camera.getPos();
        double d = o.blockEntityDist.get();
        double dist2 = be.getPos().getSquaredDistance(cam);
        if (dist2 > d * d) { ci.cancel(); return; }
        Vec3d c = Vec3d.ofCenter(be.getPos());
        if (o.behindCull.on() && com.visuals.util.Occlusion.behind(c, cam, new Vec3d(camera.getHorizontalPlane()))) { ci.cancel(); return; }
        if (o.occlusion.on() && dist2 > 9
                && com.visuals.util.Occlusion.hidden(be, new net.minecraft.util.math.Box(be.getPos()), cam, 300)) ci.cancel();
    }
}
