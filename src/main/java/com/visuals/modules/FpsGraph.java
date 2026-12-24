package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;


public class FpsGraph extends HudModule {

    private final int[] samples = new int[48];
    private int idx;
    private long lastSample;

    public FpsGraph() {
        super("FpsGraph", "FPS с графиком за последние секунды, минимум и среднее.", 0.30, 0.012);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        long now = System.currentTimeMillis();
        if (now - lastSample > 250) {
            samples[idx++ % samples.length] = mc.getCurrentFps();
            lastSample = now;
        }
        int max = 1, min = Integer.MAX_VALUE, sum = 0, n = 0;
        for (int s : samples) if (s > 0) { max = Math.max(max, s); min = Math.min(min, s); sum += s; n++; }
        if (n == 0) min = 0;
        float w = 110, h = 34;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.text(ctx, mc.getCurrentFps() + " fps", x + 7, y + 5, Theme.text(), false);
        String st = "мин " + min + " · ср " + (n == 0 ? 0 : sum / n);
        Render2D.text(ctx, st, x + w - 7 - Render2D.width(st), y + 5, Theme.text3(), false);
        float gx = x + 7, gy = y + 16, gw = w - 14, gh = 13, bw = gw / samples.length;
        for (int i = 0; i < samples.length; i++) {
            int s = samples[(idx + i) % samples.length];
            if (s <= 0) continue;
            float bh = Math.max(1, gh * s / (float) max);
            Render2D.rect(ctx, gx + i * bw, gy + gh - bh, Math.max(1, bw - 0.5f), bh, Render2D.withAlpha(Theme.accent(), 0.35f + 0.65f * i / samples.length));
        }
        return new float[]{w, h};
    }
}
