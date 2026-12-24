package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.BoolSetting;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;

import java.util.ArrayDeque;
import java.util.Deque;

public class CpsCounter extends HudModule {
    public final BoolSetting rightButton = add(new BoolSetting("Правая кнопка", true));
    private static final Deque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    public CpsCounter() {
        super("CPS", "Клики в секунду для левой и правой кнопки мыши.", 0.008, 0.56);
    }

    public static void click(int button) {
        long now = System.currentTimeMillis();
        if (button == 0) LEFT.add(now); else if (button == 1) RIGHT.add(now);
    }

    private static int count(Deque<Long> d) {
        long now = System.currentTimeMillis();
        while (!d.isEmpty() && now - d.peekFirst() > 1000) d.pollFirst();
        return d.size();
    }

    public static int left() { return count(LEFT); }
    public static int right() { return count(RIGHT); }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        String v = rightButton.on() ? left() + " | " + right() : String.valueOf(left());
        float w = Render2D.width(v) + Render2D.width(" CPS") + 14, h = 15;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.text(ctx, v, x + 7, y + 4, Theme.text(), false);
        Render2D.text(ctx, " CPS", x + 7 + Render2D.width(v), y + 4, Theme.text3(), false);
        return new float[]{w, h};
    }
}
