package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.Deque;

public class Breadcrumbs extends Module {
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xC8F5A524));
    public final NumberSetting length = add(new NumberSetting("Длина", 60, 10, 300, 5));
    public final NumberSetting width = add(new NumberSetting("Ширина", 0.12, 0.03, 0.5, 0.01));

    public static final class Point {
        public final Vec3d pos;
        public final long born = System.currentTimeMillis();
        Point(Vec3d p) { pos = p; }
    }

    public final Deque<Point> points = new ArrayDeque<>();

    public Breadcrumbs() {
        super("Breadcrumbs", "Светящаяся лента по земле там, где вы прошли.", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        Vec3d p = mc.player.getPos().add(0, 0.03, 0);
        if (points.isEmpty() || points.peekLast().pos.squaredDistanceTo(p) > 0.04) points.add(new Point(p));
        while (points.size() > length.i()) points.pollFirst();
    }

    @Override
    protected void onDisable() { points.clear(); }
}
