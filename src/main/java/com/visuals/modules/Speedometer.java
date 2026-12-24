package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import java.util.Locale;

public class Speedometer extends HudModule {

    public final ModeSetting unit = add(new ModeSetting("Единицы", "блоков/с", "блоков/с", "км/ч"));
    private double lastX, lastZ, speed;
    private final Anim shown = new Anim(6f);

    public Speedometer() {
        super("Speedometer", "Скорость передвижения в блоках в секунду или км/ч.", 0.5, 0.80);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        double dx = mc.player.getX() - lastX, dz = mc.player.getZ() - lastZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
        if (speed > 100) speed = 0;
        lastX = mc.player.getX();
        lastZ = mc.player.getZ();
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        float v = shown.target((float) speed).get();
        boolean kmh = unit.is("км/ч");
        String val = String.format(Locale.ROOT, "%.1f", kmh ? v * 3.6f : v);
        String u = kmh ? " км/ч" : " б/с";
        float w = Render2D.width(val) + Render2D.width(u) + 14, h = 15;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.text(ctx, val, x + 7, y + 4, Theme.text(), false);
        Render2D.text(ctx, u, x + 7 + Render2D.width(val), y + 4, Theme.text3(), false);
        return new float[]{w, h};
    }
}
