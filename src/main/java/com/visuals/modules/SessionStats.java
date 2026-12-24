package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import com.visuals.VisualsClient;

public class SessionStats extends HudModule {

    public SessionStats() {
        super("SessionStats", "Время в игре за сессию, убийства, удары и смерти.", 0.008, 0.50);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        long s = (System.currentTimeMillis() - VisualsClient.sessionStart) / 1000;
        String time = s >= 3600 ? String.format("%d:%02d:%02d", s / 3600, (s / 60) % 60, s % 60) : String.format("%d:%02d", s / 60, s % 60);
        String[][] rows = {{"Сессия", time}, {"Убийства", String.valueOf(VisualsClient.kills)},
                {"Удары", String.valueOf(VisualsClient.hits)}, {"Смерти", String.valueOf(VisualsClient.deaths)}};
        float lw = 0, vw = 0;
        for (String[] r : rows) { lw = Math.max(lw, Render2D.width(r[0])); vw = Math.max(vw, Render2D.width(r[1])); }
        float w = lw + vw + 24, h = 18 + rows.length * 11 + 3;
        HudStyle.panel(ctx, x, y, w, h);
        HudStyle.title(ctx, "Статистика", x + 7, y + 5);
        float ry = y + 18;
        for (String[] r : rows) {
            Render2D.text(ctx, r[0], x + 7, ry, Theme.text2(), false);
            Render2D.text(ctx, r[1], x + w - 7 - Render2D.width(r[1]), ry, Theme.text(), false);
            ry += 11;
        }
        return new float[]{w, h};
    }
}
