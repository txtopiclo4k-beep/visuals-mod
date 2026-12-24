package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundEvents;

import java.util.HashSet;
import java.util.Set;

public class DurabilityAlert extends Module {
    public final NumberSetting threshold = add(new NumberSetting("Порог, %", 15, 5, 50, 1));
    public final BoolSetting sound = add(new BoolSetting("Звук", true));
    private final Set<String> warned = new HashSet<>();
    private static final EquipmentSlot[] SLOTS = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    public DurabilityAlert() {
        super("DurabilityAlert", "Предупреждает, когда броня или оружие скоро сломается.", Category.CLIENT);
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.player.age % 10 != 0) return;
        for (EquipmentSlot s : SLOTS) {
            ItemStack st = mc.player.getEquippedStack(s);
            String key = s.name();
            if (st.isEmpty() || !st.isDamageable()) { warned.remove(key); continue; }
            float left = 1f - st.getDamage() / (float) st.getMaxDamage();
            if (left * 100 <= threshold.get()) {
                if (warned.add(key)) {
                    Notifications.push("Прочность", st.getName().getString() + ": " + Math.round(left * 100) + "%", 3);
                    if (sound.on()) mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_PLING.value(), 0.6f, 0.7f);
                }
            } else warned.remove(key);
        }
    }
}
