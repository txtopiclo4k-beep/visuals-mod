package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;

import java.util.Random;

public class Ambience extends Module {
    public final ModeSetting type = add(new ModeSetting("Тип", "Снег", "Снег", "Светлячки", "Сакура", "Листья", "Пепел", "Искры"));
    public final NumberSetting density = add(new NumberSetting("Плотность", 6, 1, 30, 1));
    public final NumberSetting range = add(new NumberSetting("Радиус", 12, 4, 32, 1));
    private final Random rnd = new Random();

    public Ambience() {
        super("Ambience", "Атмосферные частицы вокруг: снег, светлячки, лепестки, пепел.", Category.WORLD);
    }

    private ParticleEffect effect() {
        return switch (type.get()) {
            case "Светлячки" -> ParticleTypes.FIREFLY;
            case "Сакура" -> ParticleTypes.CHERRY_LEAVES;
            case "Листья" -> ParticleTypes.PALE_OAK_LEAVES;
            case "Пепел" -> ParticleTypes.WHITE_ASH;
            case "Искры" -> ParticleTypes.END_ROD;
            default -> ParticleTypes.SNOWFLAKE;
        };
    }

    @Override
    public void onTick() {
        if (mc.player == null || mc.particleManager == null) return;
        double r = range.get();
        boolean falling = type.is("Снег") || type.is("Сакура") || type.is("Листья") || type.is("Пепел");
        for (int i = 0; i < density.i(); i++) {
            double x = mc.player.getX() + (rnd.nextDouble() - 0.5) * 2 * r;
            double z = mc.player.getZ() + (rnd.nextDouble() - 0.5) * 2 * r;
            double y = mc.player.getY() + (falling ? 4 + rnd.nextDouble() * 6 : rnd.nextDouble() * 4 - 1);
            double vy = falling && type.is("Снег") ? -0.05 - rnd.nextDouble() * 0.05 : 0;
            mc.particleManager.addParticle(effect(), x, y, z, (rnd.nextDouble() - 0.5) * 0.02, vy, (rnd.nextDouble() - 0.5) * 0.02);
        }
    }
}
