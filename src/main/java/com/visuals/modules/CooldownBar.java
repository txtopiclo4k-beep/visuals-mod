package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;


public class CooldownBar extends HudModule {

    public final BoolSetting hideWhenReady = add(new BoolSetting("Прятать когда готово", true));
    private final Anim vis = new Anim(12f);

    public CooldownBar() {
        super("CooldownBar", "Полоска перезарядки удара под прицелом.", 0.5, 0.56);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        float cd = mc.player.getAttackCooldownProgress(0f);
        float a = vis.target(preview || !hideWhenReady.on() || cd < 1f ? 1f : 0f).get();
        float w = 40, h = 4;
        if (a < 0.01f) return new float[]{w, h};
        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = old * a;
        Render2D.roundRect(ctx, x, y, w, h, 2, Theme.hudBg());
        Render2D.roundRect(ctx, x + 0.5f, y + 0.5f, Math.max(3, (w - 1) * cd), h - 1, 1.5f, cd >= 1f ? Theme.text() : Theme.accent());
        Render2D.globalAlpha = old;
        return new float[]{w, h};
    }
}
