package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.particle.DustParticleEffect;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.Random;

public class Trails extends Module {
    public final ModeSetting type = add(new ModeSetting("Частицы", "Цвет", "Цвет", "Пламя", "Душа", "Снег", "Сакура", "Магия", "Сердца", "Энд", "Пепел"));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFF5A524)).visibleWhen(() -> type.is("Цвет"));
    public final NumberSetting density = add(new NumberSetting("Плотность", 2, 1, 8, 1));
    public final BoolSetting onlyMoving = add(new BoolSetting("Только в движении", true));
    private final Random rnd = new Random();

    public Trails() {
        super("Trails", "След из частиц за вами при ходьбе.", Category.RENDER);
    }

    private ParticleEffect effect() {
        return switch (type.get()) {
            case "Пламя" -> ParticleTypes.FLAME;
            case "Душа" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "Снег" -> ParticleTypes.SNOWFLAKE;
            case "Сакура" -> ParticleTypes.CHERRY_LEAVES;
            case "Магия" -> ParticleTypes.ENCHANT;
            case "Сердца" -> ParticleTypes.HEART;
            case "Энд" -> ParticleTypes.END_ROD;
            case "Пепел" -> ParticleTypes.WHITE_ASH;
            default -> new DustParticleEffect(color.get() & 0xFFFFFF, 0.9f);
        };
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.particleManager == null) return;
        var v = mc.player.getVelocity();
        boolean moving = v.x * v.x + v.z * v.z > 0.002;
        if (onlyMoving.on() && !moving) return;
        for (int i = 0; i < density.i(); i++) {
            double x = mc.player.getX() + (rnd.nextDouble() - 0.5) * 0.4;
            double y = mc.player.getY() + 0.1 + rnd.nextDouble() * 0.3;
            double z = mc.player.getZ() + (rnd.nextDouble() - 0.5) * 0.4;
            mc.particleManager.addParticle(effect(), x, y, z, 0, 0.01, 0);
        }
    }
}
