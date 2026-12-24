package com.visuals.render;

import com.visuals.VisualsClient;
import com.visuals.module.ModuleManager;
import com.visuals.modules.*;
import com.visuals.util.ColorUtil;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Vector3f;
import org.joml.Vector4f;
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

    private static final Matrix4f VIEW = new Matrix4f(), PROJ = new Matrix4f();
    private static Vec3d camPos = Vec3d.ZERO;

    /** Remembers this frame's camera so HUD code can project world points to the screen. */
    public static void capture(WorldRenderContext context) {
        VIEW.set(context.positionMatrix());
        PROJ.set(context.projectionMatrix());
        camPos = context.camera().getPos();
    }

    /** World position to GUI coordinates; null if behind the camera. */
    public static Vector3f project(Vec3d p, int sw, int sh) {
        Vector4f v = new Vector4f((float) (p.x - camPos.x), (float) (p.y - camPos.y), (float) (p.z - camPos.z), 1f);
        VIEW.transform(v);
        PROJ.transform(v);
        if (v.w <= 0.01f) return null;
        float nx = v.x / v.w, ny = v.y / v.w;
        if (Math.abs(nx) > 1.2f || Math.abs(ny) > 1.2f) return null;
        return new Vector3f((nx * 0.5f + 0.5f) * sw, (1f - (ny * 0.5f + 0.5f)) * sh, v.w);
    }

    /** Custom block outline. Returns false to skip the vanilla one. */
    public static boolean blockOutline(WorldRenderContext context, WorldRenderContext.BlockOutlineContext bc) {
        BlockOutline bo = ModuleManager.blockOutline;
        if (bo == null || !bo.isEnabled() || mc.world == null) return true;
        MatrixStack ms = context.matrixStack() != null ? context.matrixStack() : new MatrixStack();
        VoxelShape shape = bc.blockState().getOutlineShape(mc.world, bc.blockPos(), ShapeContext.of(bc.entity()));
        if (shape.isEmpty()) return true;
        double ox = bc.blockPos().getX() - bc.cameraX(), oy = bc.blockPos().getY() - bc.cameraY(), oz = bc.blockPos().getZ() - bc.cameraZ();
        if (bo.fill.on() && context.consumers() != null) {
            int c = bo.fillColor.get();
            VertexConsumer q = context.consumers().getBuffer(RenderLayer.getDebugQuads());
            for (Box b : shape.getBoundingBoxes()) {
                Box e = b.offset(ox, oy, oz).expand(0.002);
                VertexRendering.drawFilledBox(ms, q, e.minX, e.minY, e.minZ, e.maxX, e.maxY, e.maxZ,
                        ColorUtil.r(c), ColorUtil.g(c), ColorUtil.b(c), ColorUtil.a(c));
            }
        }
        VertexRendering.drawOutline(ms, bc.vertexConsumer(), shape, ox, oy, oz, bo.outline.get());
        return false;
    }

    public static void render(WorldRenderContext context) {
        if (mc.player == null || mc.world == null) return;
        boolean jump = ModuleManager.jumpCircles.isEnabled() && !ModuleManager.jumpCircles.circles.isEmpty();
        boolean tc = ModuleManager.targetCircle.isEnabled() && VisualsClient.target != null
                && System.currentTimeMillis() - VisualsClient.targetTime < ModuleManager.targetHud.showTime.get() * 1000;
        boolean hat = ModuleManager.chinaHat.isEnabled(), halo = ModuleManager.halo.isEnabled();
        boolean crumbs = ModuleManager.breadcrumbs.isEnabled() && ModuleManager.breadcrumbs.points.size() > 1;
        if (!jump && !tc && !hat && !halo && !crumbs) return;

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
            Vec3d pos = e.getLerpedPos(context.tickCounter().getTickProgress(true));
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

        float pt = context.tickCounter().getTickProgress(true);
        if (hat || halo) {
            for (PlayerEntity p : mc.world.getPlayers()) {
                boolean self = p == mc.player;
                if (self && mc.options.getPerspective().isFirstPerson() && !(hat && ModuleManager.chinaHat.firstPerson.on())) continue;
                if (p.isInvisible()) continue;
                Vec3d pos = p.getLerpedPos(pt);
                if (hat && (self || ModuleManager.chinaHat.others.on())) chinaHat(buf, m, pos, p.getHeight());
                if (halo && (self || ModuleManager.halo.others.on())) {
                    Halo h = ModuleManager.halo;
                    double bob = h.bob.on() ? Math.sin(System.currentTimeMillis() / 400.0) * 0.04 : 0;
                    flatRing(buf, m, pos.add(0, p.getHeight() + 0.25 + bob, 0), h.radius.f(), h.thickness.f(), h.color.get());
                }
            }
        }
        if (crumbs) breadcrumbs(buf, m);

        matrices.pop();
        if (own != null) own.draw();
    }

    private static void chinaHat(VertexConsumer buf, Matrix4f m, Vec3d pos, float height) {
        ChinaHat h = ModuleManager.chinaHat;
        int seg = 40;
        float r = h.radius.f();
        float bx = (float) pos.x, bz = (float) pos.z, by = (float) (pos.y + height - 0.08), ay = by + h.height.f();
        for (int i = 0; i < seg; i++) {
            double a1 = Math.PI * 2 * i / seg, a2 = Math.PI * 2 * (i + 1) / seg;
            int c = h.rainbow.on() ? Render2D.withAlpha(ColorUtil.rainbow(i * 2000L / seg, 1f, 0.6f, 1f), ColorUtil.a(h.color.get()))
                    : h.color.get();
            int rim = Render2D.withAlpha(c, 0.75f);
            float x1 = bx + (float) Math.cos(a1) * r, z1 = bz + (float) Math.sin(a1) * r;
            float x2 = bx + (float) Math.cos(a2) * r, z2 = bz + (float) Math.sin(a2) * r;
            buf.vertex(m, bx, ay, bz).color(c);
            buf.vertex(m, bx, ay, bz).color(c);
            buf.vertex(m, x2, by, z2).color(rim);
            buf.vertex(m, x1, by, z1).color(rim);
            buf.vertex(m, x1, by, z1).color(rim);
            buf.vertex(m, x2, by, z2).color(rim);
            buf.vertex(m, bx, ay, bz).color(c);
            buf.vertex(m, bx, ay, bz).color(c);
        }
    }

    private static void breadcrumbs(VertexConsumer buf, Matrix4f m) {
        Breadcrumbs b = ModuleManager.breadcrumbs;
        Breadcrumbs.Point[] pts = b.points.toArray(new Breadcrumbs.Point[0]);
        float hw = b.width.f() / 2f;
        int base = b.color.get();
        for (int i = 1; i < pts.length; i++) {
            Vec3d p1 = pts[i - 1].pos, p2 = pts[i].pos;
            double dx = p2.x - p1.x, dz = p2.z - p1.z, len = Math.sqrt(dx * dx + dz * dz);
            if (len < 1e-4 || len > 3) continue;
            float nx = (float) (-dz / len) * hw, nz = (float) (dx / len) * hw;
            int c1 = Render2D.withAlpha(base, (i - 1) / (float) pts.length), c2 = Render2D.withAlpha(base, i / (float) pts.length);
            float x1 = (float) p1.x, y1 = (float) p1.y, z1 = (float) p1.z, x2 = (float) p2.x, y2 = (float) p2.y, z2 = (float) p2.z;
            buf.vertex(m, x1 - nx, y1, z1 - nz).color(c1);
            buf.vertex(m, x1 + nx, y1, z1 + nz).color(c1);
            buf.vertex(m, x2 + nx, y2, z2 + nz).color(c2);
            buf.vertex(m, x2 - nx, y2, z2 - nz).color(c2);
            buf.vertex(m, x2 - nx, y2, z2 - nz).color(c2);
            buf.vertex(m, x2 + nx, y2, z2 + nz).color(c2);
            buf.vertex(m, x1 + nx, y1, z1 + nz).color(c1);
            buf.vertex(m, x1 - nx, y1, z1 - nz).color(c1);
        }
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
