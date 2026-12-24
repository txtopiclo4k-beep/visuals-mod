package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import java.util.HashMap;
import java.util.Map;

public class Keystrokes extends HudModule {

    public final BoolSetting mouse = add(new BoolSetting("Кнопки мыши", true));
    public final BoolSetting space = add(new BoolSetting("Пробел", true));
    public final BoolSetting cps = add(new BoolSetting("CPS на кнопках", true));
    private final Map<String, Anim> anims = new HashMap<>();

    public Keystrokes() {
        super("Keystrokes", "Показывает нажатия WASD, пробела и кнопок мыши с CPS.", 0.008, 0.62);
    }

    private void key(DrawContext ctx, String id, String label, float x, float y, float w, float h, boolean down) {
        float p = anims.computeIfAbsent(id, k -> new Anim(22f)).target(down ? 1f : 0f).get();
        Render2D.roundRect(ctx, x, y, w, h, Math.min(5, Theme.radius()), ColorUtil.lerp(Theme.hudBg(), Theme.accent(), p));
        int tc = ColorUtil.lerp(Theme.text(), Theme.onAccent(), p);
        Render2D.textCentered(ctx, label, x + w / 2f, y + h / 2f - 4, tc, false);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        float k = 20, g = 2, full = k * 3 + g * 2;
        var o = mc.options;
        key(ctx, "w", "W", x + k + g, y, k, k, o.forwardKey.isPressed());
        key(ctx, "a", "A", x, y + k + g, k, k, o.leftKey.isPressed());
        key(ctx, "s", "S", x + k + g, y + k + g, k, k, o.backKey.isPressed());
        key(ctx, "d", "D", x + (k + g) * 2, y + k + g, k, k, o.rightKey.isPressed());
        float yy = y + (k + g) * 2;
        if (mouse.on()) {
            float mw = (full - g) / 2f;
            String l = cps.on() ? CpsCounter.left() + " CPS" : "ЛКМ";
            String r = cps.on() ? CpsCounter.right() + " CPS" : "ПКМ";
            key(ctx, "lmb", l, x, yy, mw, 16, o.attackKey.isPressed());
            key(ctx, "rmb", r, x + mw + g, yy, mw, 16, o.useKey.isPressed());
            yy += 16 + g;
        }
        if (space.on()) {
            float p = anims.computeIfAbsent("space", kk -> new Anim(22f)).target(o.jumpKey.isPressed() ? 1f : 0f).get();
            Render2D.roundRect(ctx, x, yy, full, 11, Math.min(5, Theme.radius()), ColorUtil.lerp(Theme.hudBg(), Theme.accent(), p));
            Render2D.roundRect(ctx, x + full / 2f - 10, yy + 5, 20, 1.5f, 0.75f, ColorUtil.lerp(Theme.text2(), Theme.onAccent(), p));
            yy += 11;
        }
        return new float[]{full, yy - y};
    }
}
