package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

public class Compass extends HudModule {

    public final NumberSetting widthSet = add(new NumberSetting("Ширина", 160, 80, 300, 5));

    public Compass() {
        super("Compass", "Полоса компаса со сторонами света вверху экрана.", 0.5, 0.0);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        float w = widthSet.f(), h = 18;
        HudStyle.panel(ctx, x, y + 2, w, h);
        float yaw = MathHelper.wrapDegrees(mc.player.getYaw());
        float pxPerDeg = w / 180f;
        String[] names = {"Ю", "ЮЗ", "З", "СЗ", "С", "СВ", "В", "ЮВ"};
        Render2D.scissor(ctx, x + 3, y + 2, w - 6, h);
        for (int deg = -180; deg < 540; deg += 15) {
            float diff = MathHelper.wrapDegrees(deg - yaw);
            float px = x + w / 2f + diff * pxPerDeg;
            if (px < x || px > x + w) continue;
            if (Render2D.compat() && (px < x + 10 || px > x + w - 10)) continue;
            float fade = 1f - Math.min(1f, Math.abs(diff) / 90f);
            int norm = ((deg % 360) + 360) % 360;
            if (norm % 45 == 0) {
                String n = names[norm / 45];
                boolean main = norm % 90 == 0;
                int c = Render2D.withAlpha(n.equals("С") ? Theme.accent() : (main ? Theme.text() : Theme.text2()), 0.3f + 0.7f * fade);
                Render2D.textCentered(ctx, n, px, y + 7, c, false);
            } else {
                Render2D.rect(ctx, px - 0.5f, y + 10, 1, 4, Render2D.withAlpha(Theme.text3(), 0.2f + 0.6f * fade));
            }
        }
        Render2D.endScissor(ctx);
        Render2D.roundRect(ctx, x + w / 2f - 1, y + 2, 2, 3, 1, Theme.accent());
        return new float[]{w, h + 2};
    }
}
