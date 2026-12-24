package com.visuals.hud;

import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;

/** Shared look for HUD widgets: a quiet panel, muted labels, bright values. */
public final class HudStyle {
    private HudStyle() {}

    public static void panel(DrawContext ctx, float x, float y, float w, float h) {
        Render2D.roundRect(ctx, x, y, w, h, Theme.radius(), Theme.hudBg());
    }

    public static void title(DrawContext ctx, String t, float x, float y) {
        Render2D.text(ctx, t, x, y, Theme.text3(), false);
    }

    /** "label  value" row; returns width. */
    public static float row(DrawContext ctx, String label, String value, float x, float y) {
        Render2D.text(ctx, label, x, y, Theme.text3(), false);
        float lw = Render2D.width(label) + 5;
        Render2D.text(ctx, value, x + lw, y, Theme.text(), false);
        return lw + Render2D.width(value);
    }

    public static float rowWidth(String label, String value) {
        return Render2D.width(label) + 5 + Render2D.width(value);
    }
}
