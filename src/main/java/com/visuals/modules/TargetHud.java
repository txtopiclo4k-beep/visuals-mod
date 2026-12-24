package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import com.visuals.VisualsClient;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import java.util.Locale;

public class TargetHud extends HudModule {

    public final NumberSetting showTime = add(new NumberSetting("Время показа", 3.0, 1.0, 10.0, 0.5));
    public final BoolSetting head = add(new BoolSetting("Голова игрока", true));
    public final BoolSetting gradientBar = add(new BoolSetting("Цвет по здоровью", true));
    private final Anim anim = new Anim(10f), health = new Anim(8f);
    private LivingEntity shown, healthOf;

    public TargetHud() {
        super("TargetHUD", "Ник, здоровье и дистанция до цели, которую вы ударили.", 0.56, 0.56);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        LivingEntity t = VisualsClient.target;
        boolean active = t != null && System.currentTimeMillis() - VisualsClient.targetTime < showTime.get() * 1000;
        boolean show = active || preview;
        if (show) shown = active ? t : mc.player;
        float a = anim.target(show ? 1f : 0f).get();
        float w = 132, h = 40;
        if (a <= 0.01f || shown == null) return preview ? new float[]{w, h} : null;
        t = shown;
        float s = 0.92f + 0.08f * Anim.easeOutCubic(a);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x + w / 2f, y + h / 2f);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-(x + w / 2f), -(y + h / 2f));
        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = old * a;
        HudStyle.panel(ctx, x, y, w, h);
        float hp = Math.max(0, t.getHealth()), max = Math.max(1, t.getMaxHealth());
        if (t != healthOf) { health.set(hp / max); healthOf = t; }
        float sh = health.target(Math.min(1f, hp / max)).get();
        float tx = x + 8;
        if (head.on() && t instanceof AbstractClientPlayerEntity pl) {
            PlayerSkinDrawer.draw(ctx, pl.getSkinTextures(), (int) x + 6, (int) y + 6, 28, Render2D.withAlpha(0xFFFFFFFF, Render2D.globalAlpha));
            tx = x + 40;
        }
        Render2D.text(ctx, Render2D.trim(t.getDisplayName().getString(), w - (tx - x) - 8), tx, y + 7, Theme.text(), false);
        String info = String.format(Locale.ROOT, "%.1f", hp);
        Render2D.text(ctx, info, tx, y + 18, Theme.text(), false);
        float iw = Render2D.width(info);
        Render2D.text(ctx, " / " + Math.round(max), tx + iw, y + 18, Theme.text3(), false);
        if (t != mc.player) {
            String d = String.format(Locale.ROOT, "%.1f м", mc.player.distanceTo(t));
            Render2D.text(ctx, d, x + w - 8 - Render2D.width(d), y + 18, Theme.text3(), false);
        }
        float bx = tx, by = y + h - 9, bw = w - (tx - x) - 8;
        Render2D.roundRect(ctx, bx, by, bw, 3, 1.5f, Theme.raised());
        int c = gradientBar.on() ? ColorUtil.lerp(0xFFE5484D, 0xFF46A758, sh) : Theme.accent();
        Render2D.roundRect(ctx, bx, by, Math.max(3, bw * sh), 3, 1.5f, c);
        Render2D.globalAlpha = old;
        ctx.getMatrices().popMatrix();
        return new float[]{w, h};
    }
}
