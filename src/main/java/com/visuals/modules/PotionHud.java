package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import java.util.*;

public class PotionHud extends HudModule {

    public PotionHud() {
        super("PotionHUD", "Активные эффекты зелий с оставшимся временем.", 0.008, 0.25);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        Collection<StatusEffectInstance> effects = mc.player.getStatusEffects();
        List<String[]> rows = new ArrayList<>();
        for (StatusEffectInstance e : effects) {
            String n = e.getEffectType().value().getName().getString();
            if (e.getAmplifier() > 0) n += " " + (e.getAmplifier() + 1);
            int s = e.getDuration() / 20;
            String t = e.isInfinite() ? "\u221E" : String.format("%d:%02d", s / 60, s % 60);
            rows.add(new String[]{n, t, String.valueOf(e.getEffectType().value().getColor())});
        }
        if (rows.isEmpty()) {
            if (!preview) return null;
            rows.add(new String[]{"Скорость 2", "1:30", String.valueOf(0x33EBFF)});
        }
        float w = 80;
        for (String[] r : rows) w = Math.max(w, Render2D.width(r[0]) + Render2D.width(r[1]) + 30);
        float h = 18 + rows.size() * 11 + 3;
        HudStyle.panel(ctx, x, y, w, h);
        HudStyle.title(ctx, "Эффекты", x + 7, y + 5);
        float ry = y + 18;
        for (String[] r : rows) {
            Render2D.circle(ctx, x + 9, ry + 3.5f, 2.2f, 0xFF000000 | Integer.parseInt(r[2]));
            Render2D.text(ctx, r[0], x + 16, ry, Theme.text(), false);
            Render2D.text(ctx, r[1], x + w - 7 - Render2D.width(r[1]), ry, Theme.text2(), false);
            ry += 11;
        }
        return new float[]{w, h};
    }
}
