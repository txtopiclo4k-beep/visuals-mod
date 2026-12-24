package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.ModeSetting;
import com.visuals.setting.NumberSetting;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

import java.util.Random;

public class HitParticles extends Module {
    public final ModeSetting type = add(new ModeSetting("Тип", "Color",
            "Color", "Crit", "Magic", "Heart", "Flame", "Soul", "End Rod", "Totem", "Snow", "Cherry", "Firework"));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFF5A524)).visibleWhen(() -> type.is("Color"));
    public final NumberSetting size = add(new NumberSetting("Размер", 1.2, 0.3, 4.0, 0.1)).visibleWhen(() -> type.is("Color"));
    public final NumberSetting count = add(new NumberSetting("Количество", 12, 1, 60, 1));
    public final NumberSetting speed = add(new NumberSetting("Скорость", 0.25, 0.0, 1.0, 0.05));
    public final BoolSetting onlyPlayers = add(new BoolSetting("Только игроки", false));

    private final Random random = new Random();

    public HitParticles() {
        super("HitParticles", "Частицы при ударе по существу.", Category.RENDER);
    }

    private ParticleEffect effect() {
        return switch (type.get()) {
            case "Crit" -> ParticleTypes.CRIT;
            case "Magic" -> ParticleTypes.ENCHANTED_HIT;
            case "Heart" -> ParticleTypes.HEART;
            case "Flame" -> ParticleTypes.FLAME;
            case "Soul" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "End Rod" -> ParticleTypes.END_ROD;
            case "Totem" -> ParticleTypes.TOTEM_OF_UNDYING;
            case "Snow" -> ParticleTypes.SNOWFLAKE;
            case "Cherry" -> ParticleTypes.CHERRY_LEAVES;
            case "Firework" -> ParticleTypes.FIREWORK;
            default -> new DustParticleEffect(color.get() & 0xFFFFFF, size.f());
        };
    }

    public void onHit(Entity target) {
        if (!isEnabled() || mc.particleManager == null) return;
        if (onlyPlayers.on() && !(target instanceof PlayerEntity)) return;
        Vec3d p = target.getPos();
        double h = target.getHeight(), w = target.getWidth();
        float sp = speed.f();
        for (int i = 0; i < count.i(); i++) {
            double x = p.x + (random.nextDouble() - 0.5) * w;
            double y = p.y + random.nextDouble() * h;
            double z = p.z + (random.nextDouble() - 0.5) * w;
            mc.particleManager.addParticle(effect(), x, y, z,
                    (random.nextDouble() - 0.5) * sp, random.nextDouble() * sp * 0.6, (random.nextDouble() - 0.5) * sp);
        }
    }
}
