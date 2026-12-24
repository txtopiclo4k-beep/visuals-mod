package com.visuals.mixin;

import com.visuals.module.ModuleManager;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EntityRenderDispatcher.class)
public class OptEntityMixin {
    @Inject(method = "shouldRender", at = @At("HEAD"), cancellable = true)
    private <E extends Entity> void visuals$cull(E entity, Frustum frustum, double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        var o = ModuleManager.optimization;
        if (o == null || !o.isEnabled()) return;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (entity == mc.player || entity == mc.getCameraEntity()) return;
        // Never hide what vanilla shows through blocks: players (nametags), glowing / outlined
        // entities and named mobs. Occlusion culling would remove their outline and nametag too.
        if (entity instanceof PlayerEntity && (o.keepPlayers.on() || o.occlusion.on())) {
            if (o.keepPlayers.on()) return;
            double d = o.entityDist.get();
            if (entity.squaredDistanceTo(x, y, z) > d * d) cir.setReturnValue(false);
            return;
        }
        if (entity.isGlowing() || mc.hasOutline(entity) || entity.hasCustomName()) return;
        double d = o.entityDist.get();
        double dist2 = entity.squaredDistanceTo(x, y, z);
        if (dist2 > d * d) { cir.setReturnValue(false); return; }
        if (o.occlusion.on() && dist2 > 9
                && com.visuals.util.Occlusion.hidden(entity, entity.getBoundingBox(), new net.minecraft.util.math.Vec3d(x, y, z), 200))
            cir.setReturnValue(false);
    }
}
