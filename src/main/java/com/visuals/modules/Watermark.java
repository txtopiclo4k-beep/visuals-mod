package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class Watermark extends HudModule {

    public final BoolSetting fps = add(new BoolSetting("FPS", true));
    public final BoolSetting ping = add(new BoolSetting("Пинг", true));
    public final BoolSetting time = add(new BoolSetting("Время", true));
    public final BoolSetting name = add(new BoolSetting("Ник", false));
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    public Watermark() {
        super("Watermark", "Плашка с названием, FPS, пингом и временем.", 0.008, 0.012);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        List<String> parts = new ArrayList<>();
        if (name.on()) parts.add(mc.getSession().getUsername());
        if (fps.on()) parts.add(mc.getCurrentFps() + " fps");
        if (ping.on()) {
            PlayerListEntry e = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            parts.add((e == null ? 0 : e.getLatency()) + " ms");
        }
        if (time.on()) parts.add(LocalTime.now().format(TIME));
        String title = "Visuals";
        float w = 10 + 5 + Render2D.width(title) + 8;
        for (String p : parts) w += Render2D.width(p) + 12;
        float h = 17;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.roundRect(ctx, x + 7, y + 7, 3, 3, 1.5f, Theme.accent());
        float tx = x + 14;
        Render2D.text(ctx, title, tx, y + 5, Theme.text(), false);
        tx += Render2D.width(title) + 8;
        for (String p : parts) {
            Render2D.rect(ctx, tx - 5, y + 5, 1, 7, Theme.line());
            Render2D.text(ctx, p, tx + 2, y + 5, Theme.text2(), false);
            tx += Render2D.width(p) + 12;
        }
        return new float[]{w - 4, h};
    }
}
