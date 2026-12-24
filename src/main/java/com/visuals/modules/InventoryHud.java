package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public class InventoryHud extends HudModule {

    public final BoolSetting background = add(new BoolSetting("Фон", true));

    public InventoryHud() {
        super("InventoryHUD", "Содержимое инвентаря прямо на экране.", 1.0, 0.5);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        float w = 9 * 18 + 8, h = 3 * 18 + 8;
        if (background.on()) HudStyle.panel(ctx, x, y, w, h);
        for (int i = 0; i < 27; i++) {
            float sx = x + 4 + (i % 9) * 18, sy = y + 4 + (i / 9) * 18;
            Render2D.roundRect(ctx, sx, sy, 17, 17, 3, Render2D.withAlpha(Theme.raised(), 0.55f));
            ItemStack s = mc.player.getInventory().getStack(9 + i);
            if (s.isEmpty()) continue;
            ctx.drawItem(s, (int) sx, (int) sy);
            ctx.drawStackOverlay(mc.textRenderer, s, (int) sx, (int) sy);
        }
        return new float[]{w, h};
    }
}
