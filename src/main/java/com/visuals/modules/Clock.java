package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Clock extends HudModule {

    public final BoolSetting seconds = add(new BoolSetting("Секунды", false));
    public final BoolSetting date = add(new BoolSetting("Дата", false));
    public final BoolSetting gameTime = add(new BoolSetting("Игровое время", true));

    public Clock() {
        super("Clock", "Реальное время, дата и время суток в игре.", 0.008, 0.08);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        LocalDateTime now = LocalDateTime.now();
        String t = now.format(DateTimeFormatter.ofPattern(seconds.on() ? "HH:mm:ss" : "HH:mm"));
        if (date.on()) t = now.format(DateTimeFormatter.ofPattern("dd.MM")) + "  " + t;
        String g = null;
        if (gameTime.on()) {
            long ticks = (mc.world.getTimeOfDay() + 6000) % 24000;
            g = String.format("%02d:%02d", ticks / 1000, (ticks % 1000) * 60 / 1000);
        }
        float w = Render2D.width(t) + 14 + (g == null ? 0 : Render2D.width(g) + Render2D.width("в игре") + 18), h = 15;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.text(ctx, t, x + 7, y + 4, Theme.text(), false);
        if (g != null) {
            float gx = x + 7 + Render2D.width(t) + 7;
            Render2D.rect(ctx, gx, y + 4, 1, 7, Theme.line());
            Render2D.text(ctx, g, gx + 6, y + 4, Theme.text(), false);
            Render2D.text(ctx, "в игре", gx + 10 + Render2D.width(g), y + 4, Theme.text3(), false);
        }
        return new float[]{w, h};
    }
}
