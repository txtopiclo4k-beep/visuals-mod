package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LightningEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;

import java.util.Random;

public class KillEffect extends Module {
    public final ModeSetting mode = add(new ModeSetting("Эффект", "Молния", "Молния", "Тотем", "Взрыв", "Души"));
    public final BoolSetting sound = add(new BoolSetting("Звук", true));
    private final Random rnd = new Random();

    public KillEffect() {
        super("KillEffect", "Эффект на месте убитой цели: молния, тотем, взрыв частиц.", Category.RENDER);
    }

    public void onKill(LivingEntity e) {
        if (mc.world == null) return;
        double x = e.getX(), y = e.getY(), z = e.getZ();
        switch (mode.get()) {
            case "Молния" -> {
                LightningEntity l = new LightningEntity(EntityType.LIGHTNING_BOLT, mc.world);
                l.setCosmetic(true);
                l.refreshPositionAfterTeleport(x, y, z);
                mc.world.addEntity(l);
            }
            case "Тотем" -> burst(ParticleTypes.TOTEM_OF_UNDYING, x, y, z, 60, 0.6);
            case "Взрыв" -> {
                mc.world.addParticleClient(ParticleTypes.EXPLOSION_EMITTER, x, y + 1, z, 0, 0, 0);
                burst(ParticleTypes.FLAME, x, y, z, 30, 0.3);
            }
            default -> burst(ParticleTypes.SOUL, x, y, z, 40, 0.15);
        }
        if (sound.on() && !mode.is("Молния")) {
            mc.world.playSoundClient(x, y, z, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8f, 0.6f, false);
        }
    }

    private void burst(net.minecraft.particle.ParticleEffect p, double x, double y, double z, int n, double sp) {
        for (int i = 0; i < n; i++) {
            mc.particleManager.addParticle(p, x, y + rnd.nextDouble() * 1.8, z,
                    (rnd.nextDouble() - 0.5) * sp, rnd.nextDouble() * sp, (rnd.nextDouble() - 0.5) * sp);
        }
    }
}
