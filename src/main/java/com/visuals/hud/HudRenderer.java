package com.visuals.hud;

import com.visuals.gui.ClickGuiScreen;
import com.visuals.gui.HudEditorScreen;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.modules.*;
import com.visuals.render.WorldEffects;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import org.joml.Vector3f;

import java.util.Iterator;
import java.util.Locale;

public final class HudRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();

    private HudRenderer() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        if (mc.player == null || mc.options.hudHidden) return;
        if (mc.currentScreen instanceof HudEditorScreen) return; // the editor draws its own preview
        boolean preview = mc.currentScreen instanceof ClickGuiScreen;
        draw(ctx, preview);
    }

    public static void renderEditor(DrawContext ctx) {
        if (mc.player == null) return;
        draw(ctx, true);
    }

    private static void draw(DrawContext ctx, boolean preview) {
        Render2D.globalAlpha = 1f;
        Render2D.useCustomFont = ModuleManager.clickGui.hudFont.on();
        Anim.speedMul = ModuleManager.clickGui.animSpeed.f();
        int sw = ctx.getScaledWindowWidth(), sh = ctx.getScaledWindowHeight();

        if (ModuleManager.damageNumbers.isEnabled()) damageNumbers(ctx, sw, sh);
        if (ModuleManager.crosshair.isEnabled()) crosshair(ctx);
        if (ModuleManager.hitMarker.isEnabled()) hitMarker(ctx, sw, sh);

        layout(sw, sh);
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof HudModule h) || !h.isEnabled()) continue;
            float[] size = h.draw(ctx, h.drawX, h.drawY, preview);
            if (size != null) {
                h.lastW = size[0];
                h.lastH = size[1];
            }
        }
        if (ModuleManager.notifications.isEnabled()) notifications(ctx, sw, sh);
        Render2D.useCustomFont = true;
    }

    /** Places elements; ones still at their default spot are pushed down so they never overlap. */
    private static void layout(int sw, int sh) {
        java.util.List<HudModule> fixed = new java.util.ArrayList<>(), auto = new java.util.ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof HudModule h) || !h.isEnabled()) continue;
            h.place(sw, sh);
            (h.atDefault() ? auto : fixed).add(h);
        }
        auto.sort((a, b) -> Double.compare(a.defY, b.defY));
        java.util.List<HudModule> placed = new java.util.ArrayList<>(fixed);
        for (HudModule h : auto) {
            boolean moved = true;
            int guard = 0;
            while (moved && guard++ < 20) {
                moved = false;
                for (HudModule o : placed) {
                    if (h.drawX < o.drawX + o.lastW && h.drawX + h.lastW > o.drawX
                            && h.drawY < o.drawY + o.lastH && h.drawY + h.lastH > o.drawY) {
                        h.drawY = o.drawY + o.lastH + 4;
                        moved = true;
                    }
                }
            }
            if (h.drawY + h.lastH > sh) h.place(sw, sh);
            placed.add(h);
        }
    }

    // ---------------------------------------------------------------- notifications
    private static void notifications(DrawContext ctx, int sw, int sh) {
        long life = (long) (ModuleManager.notifications.time.get() * 1000);
        long now = System.currentTimeMillis();
        float baseY = sh - 8;
        Iterator<Notifications.Note> it = Notifications.NOTES.iterator();
        while (it.hasNext()) if (now - it.next().born > life + 300) it.remove();
        float y = baseY;
        for (int i = Notifications.NOTES.size() - 1; i >= 0; i--) {
            Notifications.Note n = Notifications.NOTES.get(i);
            long age = now - n.born;
            float in = Anim.easeOutCubic(Math.min(1f, age / 220f));
            float out = age > life ? 1f - Math.min(1f, (age - life) / 300f) : 1f;
            float w = Math.max(120, Math.max(Render2D.width(n.title), Render2D.width(n.text)) + 30), h = 28;
            float targetY = y - h;
            if (n.y < 0) n.y = targetY;
            n.y += (targetY - n.y) * 0.25f;
            float x = sw - 8 - w + (1f - in) * (w + 10);
            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = out;
            HudStyle.panel(ctx, x, n.y, w, h);
            int dot = switch (n.kind) {
                case 1 -> 0xFF46A758;
                case 2 -> Theme.text3();
                case 3 -> Theme.accent();
                default -> Theme.text2();
            };
            Render2D.roundRect(ctx, x + 8, n.y + 9, 4, 4, 2, dot);
            Render2D.text(ctx, n.title, x + 17, n.y + 6, Theme.text(), false);
            Render2D.text(ctx, n.text, x + 17, n.y + 16, Theme.text2(), false);
            float prog = Math.min(1f, age / (float) life);
            Render2D.rect(ctx, x + 8, n.y + h - 2, (w - 16) * (1f - prog), 1, Render2D.withAlpha(Theme.text(), 0.15f));
            Render2D.globalAlpha = old;
            y = n.y - 4;
        }
    }

    // ---------------------------------------------------------------- damage numbers (world -> screen)
    private static void damageNumbers(DrawContext ctx, int sw, int sh) {
        DamageNumbers dn = ModuleManager.damageNumbers;
        long life = (long) (dn.lifetime.get() * 1000);
        for (DamageNumbers.Num n : dn.nums) {
            float t = Math.min(1f, (System.currentTimeMillis() - n.born) / (float) life);
            Vector3f s = WorldEffects.project(n.pos.add(0, t * 0.6, 0), sw, sh);
            if (s == null) continue;
            float pop = t < 0.15f ? 0.6f + 0.4f * Anim.easeOutBack(t / 0.15f) : 1f;
            float sc = dn.scale.f() * pop;
            String txt = n.amount >= 0 ? String.format(Locale.ROOT, "%.1f", n.amount) : String.format(Locale.ROOT, "+%.1f", -n.amount);
            int col = n.amount >= 0 ? (n.amount >= 6 ? 0xFFE5484D : ColorUtil.lerp(0xFFFFFFFF, Theme.accent(), Math.min(1f, n.amount / 6f))) : 0xFF46A758;
            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = 1f - Math.max(0, (t - 0.6f) / 0.4f);
            Render2D.text(ctx, txt, s.x - Render2D.width(txt) * sc / 2f, s.y, col, true, sc);
            Render2D.globalAlpha = old;
        }
    }

    // ---------------------------------------------------------------- hit marker
    private static void hitMarker(DrawContext ctx, int sw, int sh) {
        HitMarker hm = ModuleManager.hitMarker;
        float t = (System.currentTimeMillis() - hm.lastHit) / (float) (hm.time.get() * 1000);
        if (t >= 1f || hm.lastHit == 0) return;
        float cx = sw / 2f, cy = sh / 2f;
        int col = hm.lastCrit && hm.critColor.on() ? Theme.accent() : hm.color.get();
        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = 1f - t * t;
        float sz = hm.size.f(), gap = 3 + t * 2;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx, cy);
        ctx.getMatrices().rotate((float) Math.toRadians(45));
        for (int i = 0; i < 4; i++) {
            Render2D.roundRect(ctx, gap, -0.6f, sz, 1.2f, 0.6f, col);
            ctx.getMatrices().rotate((float) Math.toRadians(90));
        }
        ctx.getMatrices().popMatrix();
        Render2D.globalAlpha = old;
    }

    // ---------------------------------------------------------------- crosshair
    private static float dynGap = 0;

    private static void crosshair(DrawContext ctx) {
        if (!mc.options.getPerspective().isFirstPerson()) return;
        if (mc.currentScreen != null && !(mc.currentScreen instanceof ClickGuiScreen)) return;
        Crosshair c = ModuleManager.crosshair;
        float cx = ctx.getScaledWindowWidth() / 2f, cy = ctx.getScaledWindowHeight() / 2f;
        float cooldown = mc.player.getAttackCooldownProgress(0f);
        float targetGap = c.dynamic.on() ? (1f - cooldown) * 4f : 0f;
        dynGap += (targetGap - dynGap) * 0.3f;
        float gap = c.gap.f() + dynGap, len = c.length.f(), th = c.thickness.f();
        int col = c.color.get();
        int outline = 0xA0000000;
        String st = c.style.get();
        if (st.equals("Cross") || st.equals("Cross+Dot")) {
            float[][] bars = {
                    {cx - th / 2, cy - gap - len, th, len},
                    {cx - th / 2, cy + gap, th, len},
                    {cx - gap - len, cy - th / 2, len, th},
                    {cx + gap, cy - th / 2, len, th}};
            for (float[] b : bars) {
                if (c.outline.on()) Render2D.roundRect(ctx, b[0] - 0.5f, b[1] - 0.5f, b[2] + 1, b[3] + 1, 0.5f, outline);
                Render2D.roundRect(ctx, b[0], b[1], b[2], b[3], 0.3f, col);
            }
        }
        if (st.equals("Dot") || st.equals("Cross+Dot")) {
            float r = Math.max(1f, th);
            if (c.outline.on()) Render2D.circle(ctx, cx, cy, r + 0.5f, outline);
            Render2D.circle(ctx, cx, cy, r, col);
        }
        if (st.equals("Circle")) {
            float r = gap + len / 2f + 1;
            if (c.outline.on()) ring(ctx, cx, cy, r, th + 1f, outline);
            ring(ctx, cx, cy, r, th, col);
        }
    }

    private static void ring(DrawContext ctx, float cx, float cy, float r, float th, int col) {
        int seg = Math.max(24, (int) (r * 8));
        for (int i = 0; i < seg; i++) {
            double ang = Math.PI * 2 * i / seg;
            Render2D.circle(ctx, cx + (float) Math.cos(ang) * r, cy + (float) Math.sin(ang) * r, th / 2f, col);
        }
    }
}
