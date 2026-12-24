package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;

public class HitSound extends Module {
    public final ModeSetting sound = add(new ModeSetting("Звук", "Колокол", "Колокол", "Клик", "Опыт", "Пиу", "Бас", "Наковальня"));
    public final NumberSetting volume = add(new NumberSetting("Громкость", 0.6, 0.1, 1.0, 0.05));
    public final NumberSetting pitch = add(new NumberSetting("Тон", 1.0, 0.5, 2.0, 0.05));

    public HitSound() {
        super("HitSound", "Свой звук при каждом ударе по цели.", Category.CLIENT);
    }

    public void play() {
        if (mc.player == null) return;
        SoundEvent e = switch (sound.get()) {
            case "Клик" -> SoundEvents.UI_BUTTON_CLICK.value();
            case "Опыт" -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            case "Пиу" -> SoundEvents.BLOCK_NOTE_BLOCK_PLING.value();
            case "Бас" -> SoundEvents.BLOCK_NOTE_BLOCK_BASS.value();
            case "Наковальня" -> SoundEvents.BLOCK_ANVIL_LAND;
            default -> SoundEvents.BLOCK_NOTE_BLOCK_BELL.value();
        };
        mc.player.playSound(e, volume.f(), pitch.f());
    }
}
