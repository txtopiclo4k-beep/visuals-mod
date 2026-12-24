package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class TotemCounter extends HudModule {

    public final BoolSetting hideZero = add(new BoolSetting("Скрывать при нуле", false));

    public TotemCounter() {
        super("TotemCounter", "Сколько тотемов бессмертия у вас в инвентаре.", 0.40, 0.86);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        int n = 0;
        var inv = mc.player.getInventory();
        for (int i = 0; i < inv.size(); i++) {
            ItemStack s = inv.getStack(i);
            if (s.isOf(Items.TOTEM_OF_UNDYING)) n += s.getCount();
        }
        if (mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING) && n == 0) n = mc.player.getOffHandStack().getCount();
        if (n == 0 && hideZero.on() && !preview) return null;
        String t = String.valueOf(n);
        float w = 22 + Render2D.width(t) + 6, h = 20;
        HudStyle.panel(ctx, x, y, w, h);
        ctx.drawItem(new ItemStack(Items.TOTEM_OF_UNDYING), (int) x + 2, (int) y + 2);
        Render2D.text(ctx, t, x + 21, y + 6, n == 0 ? 0xFFE5484D : Theme.text(), false);
        return new float[]{w, h};
    }
}
