package com.visuals.render;

import com.visuals.VisualsClient;
import com.visuals.module.ModuleManager;
import com.visuals.modules.JumpCircles;
import com.visuals.modules.TargetCircle;
import com.visuals.util.Render2D;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class WorldEffects {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private WorldEffects() {}

    public static void render(WorldRenderContext context) {
        if (mc.player == null || mc.world == null) return;
        boolean jump = ModuleManager.jumpCircles.isEnabled() && !ModuleManager.jumpCircles.circles.isEmpty();
        boolean tc = ModuleManager.targetCircle.isEnabled() && VisualsClient.target != null
                && System.currentTimeMillis() - VisualsClient.targetTime < ModuleManager.targetHud.showTime.get() * 1000;
        if (!jump && !tc) return;

        MatrixStack matrices = context.matrixStack() != null ? context.matrixStack() : new MatrixStack();
        VertexConsumerProvider.Immediate own = null;
        VertexConsumerProvider consumers = context.consumers();
        if (consumers == null) {
            own = mc.getBufferBuilders().getEntityVertexConsumers();
            consumers = own;
        }
        Vec3d cam = context.camera().getPos();
        VertexConsumer buf = consumers.getBuffer(RenderLayer.getDebugQuads());

        matrices.push();
        matrices.translate(-cam.x, -cam.y, -cam.z);
        Matrix4f m = matrices.peek().getPositionMatrix();

        if (jump) {
            JumpCircles jc = ModuleManager.jumpCircles;
            long life = (long) (jc.lifetime.get() * 1000);
            for (JumpCircles.Circle c : jc.circles) {
                float t = Math.min(1f, (System.currentTimeMillis() - c.born) / (float) life);
                float ease = 1f - (float) Math.pow(1 - t, 3);
                float r = jc.radius.f() * ease;
                int col = Render2D.withAlpha(jc.color.get(), 1f - t);
                flatRing(buf, m, c.pos, r, jc.thickness.f(), col);
            }
        }

        if (tc) {
            TargetCircle t = ModuleManager.targetCircle;
            LivingEntity e = VisualsClient.target;
            float pt = context.tickCounter().getTickProgress(true);
            Vec3d pos = e.getLerpedPos(pt);
            double time = System.currentTimeMillis() / 1000.0 * t.speed.get();
            double wave = (Math.sin(time * 2) + 1) / 2; // 0..1
            double y = pos.y + e.getHeight() * wave;
            float radius = e.getWidth() * 0.8f;
            int col = t.color.get();
            flatRing(buf, m, new Vec3d(pos.x, y, pos.z), radius, t.thickness.f(), col);
            // soft trail below/above the ring
            double dir = Math.cos(time * 2) > 0 ? -1 : 1;
            for (int i = 1; i <= 4; i++) {
                double ty = y + dir * i * 0.06;
                flatRing(buf, m, new Vec3d(pos.x, ty, pos.z), radius, t.thickness.f(), Render2D.withAlpha(col, 0.45f / i));
            }
        }

        matrices.pop();
        if (own != null) own.draw();
    }

    /** Horizontal ring made of quads (drawn double-sided). */
    private static void flatRing(VertexConsumer buf, Matrix4f m, Vec3d c, float radius, float thickness, int color) {
        if (radius <= 0.01f || ((color >>> 24) & 0xFF) < 3) return;
        int seg = 48;
        float inner = Math.max(0, radius - thickness);
        float x = (float) c.x, y = (float) c.y, z = (float) c.z;
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
            float c2 = (float) Math.cos(a2), s2 = (float) Math.sin(a2);
            // top face
            buf.vertex(m, x + c1 * inner, y, z + s1 * inner).color(color);
            buf.vertex(m, x + c2 * inner, y, z + s2 * inner).color(color);
            buf.vertex(m, x + c2 * radius, y, z + s2 * radius).color(color);
            buf.vertex(m, x + c1 * radius, y, z + s1 * radius).color(color);
            // bottom face
            buf.vertex(m, x + c1 * radius, y, z + s1 * radius).color(color);
            buf.vertex(m, x + c2 * radius, y, z + s2 * radius).color(color);
            buf.vertex(m, x + c2 * inner, y, z + s2 * inner).color(color);
            buf.vertex(m, x + c1 * inner, y, z + s1 * inner).color(color);
        }
    }
}
