package com.visuals.hud;

import com.visuals.VisualsClient;
import com.visuals.gui.ClickGuiScreen;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.modules.*;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class HudRenderer {
    private static final MinecraftClient mc = MinecraftClient.getInstance();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private static final Map<Module, Anim> listAnims = new HashMap<>();
    private static final Anim targetAnim = new Anim(10f);
    private static final Anim healthAnim = new Anim(8f);
    private static LivingEntity lastShown;

    private HudRenderer() {}

    public static void render(DrawContext ctx, RenderTickCounter tick) {
        if (mc.player == null || mc.options.hudHidden) return;
        Render2D.globalAlpha = 1f;
        Anim.speedMul = ModuleManager.clickGui.animSpeed.f();
        if (ModuleManager.watermark.isEnabled()) watermark(ctx);
        if (ModuleManager.moduleList.isEnabled()) moduleList(ctx);
        if (ModuleManager.potionHud.isEnabled()) potions(ctx);
        targetHud(ctx);
        if (ModuleManager.crosshair.isEnabled()) crosshair(ctx);
    }

    private static int accent(long offset) {
        return ModuleManager.clickGui.accent.get(offset);
    }

    private static float radius() {
        return ModuleManager.clickGui.radius.f();
    }

    // ---------------------------------------------------------------- watermark
    private static void watermark(DrawContext ctx) {
        Watermark w = ModuleManager.watermark;
        List<String> parts = new ArrayList<>();
        if (w.fps.on()) parts.add(mc.getCurrentFps() + " fps");
        if (w.ping.on()) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            parts.add((e == null ? 0 : e.getLatency()) + " ms");
        }
        if (w.time.on()) parts.add(LocalTime.now().format(TIME));
        if (w.coords.on()) parts.add(String.format("%d %d %d", (int) mc.player.getX(), (int) mc.player.getY(), (int) mc.player.getZ()));

        String title = "Visuals";
        String rest = parts.isEmpty() ? "" : "  " + String.join("  \u2022  ", parts);
        float x = w.x.f(), y = w.y.f();
        float width = Render2D.width(title) + Render2D.width(rest) + 16;
        float h = 16;
        Render2D.roundRect(ctx, x, y, width, h, radius(), 0xC0101014);
        Render2D.roundRect(ctx, x + 4, y + h - 3, width - 8, 1.5f, 1f, accent(0));
        Render2D.text(ctx, title, x + 8, y + 4, accent(0), true);
        Render2D.text(ctx, rest, x + 8 + Render2D.width(title), y + 4, 0xFFE6E6EE, true);
    }

    // ---------------------------------------------------------------- module list
    private static void moduleList(DrawContext ctx) {
        ModuleList ml = ModuleManager.moduleList;
        int sw = ctx.getScaledWindowWidth();
        List<Module> mods = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (!m.showInList()) continue;
            Anim a = listAnims.computeIfAbsent(m, k -> new Anim(0f, 12f));
            a.target(m.isEnabled() ? 1f : 0f);
            if (m.isEnabled() || a.peek() > 0.01f) mods.add(m);
        }
        mods.sort(Comparator.comparingInt((Module m) -> Render2D.width(m.getName())).reversed());
        float y = 4;
        int i = 0;
        for (Module m : mods) {
            float t = listAnims.get(m).get();
            if (t <= 0.01f) continue;
            String name = m.getName();
            float w = Render2D.width(name) + 10;
            float h = 13 * t;
            float x = sw - 4 - w * Anim.easeOutCubic(t);
            int color = switch (ml.colorMode.get()) {
                case "Rainbow" -> ColorUtil.rainbow(i * 150L, 1f, 0.7f, 1f);
                case "White" -> 0xFFFFFFFF;
                default -> accent(i * 150L);
            };
            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = t;
            if (ml.background.on()) Render2D.roundRect(ctx, x, y, w, 12, Math.min(4, radius()), 0xB0101014);
            if (ml.sideBar.on()) Render2D.roundRect(ctx, x + w - 2, y + 2, 1.5f, 8, 1, color);
            Render2D.text(ctx, name, x + 4, y + 2, color, true);
            Render2D.globalAlpha = old;
            y += h;
            i++;
        }
    }

    // ---------------------------------------------------------------- potions
    private static void potions(DrawContext ctx) {
        PotionHud p = ModuleManager.potionHud;
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;
        float x = p.x.f(), y = p.y.f();
        float w = 0;
        List<String[]> rows = new ArrayList<>();
        for (StatusEffectInstance e : effects) {
            String name = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) name += " " + (e.getAmplifier() + 1);
            String time = e.isInfinite() ? "\u221E" : formatTicks(e.getDuration());
            rows.add(new String[]{name, time, String.valueOf(e.getEffectType().value().getColor())});
            w = Math.max(w, Render2D.width(name) + Render2D.width(time) + 22);
        }
        float h = 16 + rows.size() * 11 + 2;
        Render2D.roundRect(ctx, x, y, w, h, radius(), 0xC0101014);
        Render2D.text(ctx, "Potions", x + 6, y + 4, accent(0), true);
        float ry = y + 16;
        for (String[] r : rows) {
            int c = 0xFF000000 | Integer.parseInt(r[2]);
            Render2D.circle(ctx, x + 8, ry + 3.5f, 2.5f, c);
            Render2D.text(ctx, r[0], x + 14, ry, 0xFFE6E6EE, true);
            Render2D.text(ctx, r[1], x + w - 6 - Render2D.width(r[1]), ry, 0xFFA0A0B0, true);
            ry += 11;
        }
    }

    private static String formatTicks(int ticks) {
        int s = ticks / 20;
        return String.format("%d:%02d", s / 60, s % 60);
    }

    // ---------------------------------------------------------------- target hud
    private static void targetHud(DrawContext ctx) {
        TargetHud th = ModuleManager.targetHud;
        LivingEntity t = VisualsClient.target;
        boolean preview = mc.currentScreen instanceof ClickGuiScreen;
        boolean show = th.isEnabled() && ((t != null && System.currentTimeMillis() - VisualsClient.targetTime < th.showTime.get() * 1000) || preview);
        if (show) {
            if (t == null || preview && (System.currentTimeMillis() - VisualsClient.targetTime > th.showTime.get() * 1000)) t = mc.player;
            lastShown = t;
        }
        float a = targetAnim.target(show ? 1f : 0f).get();
        if (a <= 0.01f || lastShown == null) return;
        t = lastShown;

        float w = 140, h = 42;
        float cx = ctx.getScaledWindowWidth() / 2f + th.x.f();
        float cy = ctx.getScaledWindowHeight() / 2f + th.y.f();
        float s = 0.7f + 0.3f * Anim.easeOutBack(a);

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx + w / 2f, cy + h / 2f);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-(cx + w / 2f), -(cy + h / 2f));
        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = a;

        float x = cx, y = cy;
        Render2D.roundRect(ctx, x, y, w, h, radius() + 2, 0xD0101014);

        float hp = Math.max(0, t.getHealth()), max = Math.max(1, t.getMaxHealth());
        if (t != lastHealthEntity) { healthAnim.set(hp / max); lastHealthEntity = t; }
        float shown = healthAnim.target(Math.min(1f, hp / max)).get();

        float textX = x + 8;
        if (th.head.on() && t instanceof AbstractClientPlayerEntity pl) {
            Render2D.roundRect(ctx, x + 5, y + 5, 32, 32, radius(), 0xFF1E1E24);
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(x + 7, y + 7);
            PlayerSkinDrawer.draw(ctx, pl.getSkinTextures(), 0, 0, 28, Render2D.withAlpha(0xFFFFFFFF, a));
            ctx.getMatrices().popMatrix();
            textX = x + 42;
        }
        String name = t.getDisplayName().getString();
        if (Render2D.width(name) > w - (textX - x) - 6) name = mc.textRenderer.trimToWidth(name, (int) (w - (textX - x) - 12)) + "..";
        Render2D.text(ctx, name, textX, y + 6, 0xFFFFFFFF, true);
        String info = String.format(Locale.ROOT, "%.1f HP", hp);
        if (t != mc.player) info += String.format(Locale.ROOT, "  \u2022  %.1fm", mc.player.distanceTo(t));
        Render2D.text(ctx, info, textX, y + 17, 0xFFA0A0B0, true);

        float barX = textX, barY = y + h - 10, barW = w - (textX - x) - 8, barH = 4;
        Render2D.roundRect(ctx, barX, barY, barW, barH, 2, 0xFF2A2A32);
        int c1 = accent(0);
        int c2 = ColorUtil.lerp(0xFFFF4D4D, 0xFF4DFF88, shown);
        if (th.gradientBar.on()) {
            float bw = Math.max(barH, barW * shown);
            Render2D.roundRect(ctx, barX, barY, bw, barH, 2, c2);
            Render2D.roundRect(ctx, barX + bw * 0.5f, barY, bw * 0.5f, barH, 2, ColorUtil.lerp(c2, c1, 0.6f));
        } else {
            Render2D.roundRect(ctx, barX, barY, Math.max(barH, barW * shown), barH, 2, c1);
        }

        Render2D.globalAlpha = old;
        ctx.getMatrices().popMatrix();
    }

    private static LivingEntity lastHealthEntity;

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

    /** Draws a ring by plotting small dots around the circumference. */
    private static void ring(DrawContext ctx, float cx, float cy, float r, float th, int col) {
        int seg = Math.max(24, (int) (r * 8));
        for (int i = 0; i < seg; i++) {
            double ang = Math.PI * 2 * i / seg;
            float px = cx + (float) Math.cos(ang) * r, py = cy + (float) Math.sin(ang) * r;
            Render2D.circle(ctx, px, py, th / 2f, col);
        }
    }
}
