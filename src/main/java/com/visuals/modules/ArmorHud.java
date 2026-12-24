package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public class ArmorHud extends HudModule {

    public final ModeSetting layout = add(new ModeSetting("Расположение", "Горизонтально", "Горизонтально", "Вертикально"));
    public final ModeSetting dura = add(new ModeSetting("Прочность", "Проценты", "Проценты", "Число", "Нет"));
    public final BoolSetting hand = add(new BoolSetting("Предмет в руке", true));
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};

    public ArmorHud() {
        super("ArmorHUD", "Броня и предмет в руке с прочностью.", 0.62, 0.86);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        java.util.List<ItemStack> items = new java.util.ArrayList<>();
        for (EquipmentSlot s : SLOTS) items.add(mc.player.getEquippedStack(s));
        if (hand.on()) items.add(mc.player.getMainHandStack());
        boolean any = false;
        for (ItemStack s : items) if (!s.isEmpty()) any = true;
        if (!any) {
            if (!preview) return null;
            items.set(0, new ItemStack(Items.DIAMOND_HELMET));
            items.set(1, new ItemStack(Items.DIAMOND_CHESTPLATE));
        }
        boolean vert = layout.is("Вертикально");
        float cell = vert ? 18 : 22, w = 0, h = 0;
        float cx = x, cy = y;
        for (ItemStack s : items) {
            if (s.isEmpty()) continue;
            ctx.drawItem(s, (int) cx + 2, (int) cy + 1);
            String d = durText(s);
            if (vert) {
                if (d != null) Render2D.text(ctx, d, cx + 22, cy + 5, durColor(s), false);
                w = Math.max(w, 22 + (d == null ? 0 : Render2D.width(d)));
                cy += cell;
                h += cell;
            } else {
                if (d != null) Render2D.textCentered(ctx, d, cx + 10, cy + 19, durColor(s), false);
                cx += cell;
                w += cell;
                h = d != null || h > 0 ? 28 : 18;
            }
        }
        return new float[]{Math.max(18, w), Math.max(18, h)};
    }

    private String durText(ItemStack s) {
        if (!s.isDamageable() || dura.is("Нет")) return s.getCount() > 1 ? String.valueOf(s.getCount()) : null;
        int left = s.getMaxDamage() - s.getDamage();
        return dura.is("Число") ? String.valueOf(left) : Math.round(100f * left / s.getMaxDamage()) + "%";
    }

    private int durColor(ItemStack s) {
        if (!s.isDamageable()) return Theme.text();
        float f = 1f - s.getDamage() / (float) s.getMaxDamage();
        return f > 0.5f ? Theme.text() : ColorUtil.lerp(0xFFE5484D, 0xFFF5A524, f * 2);
    }
}
