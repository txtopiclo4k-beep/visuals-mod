package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class DamageNumbers extends Module {
    public final NumberSetting lifetime = add(new NumberSetting("Время жизни", 1.0, 0.4, 3.0, 0.1));
    public final NumberSetting scale = add(new NumberSetting("Размер", 1.2, 0.6, 2.5, 0.1));
    public final BoolSetting heal = add(new BoolSetting("Лечение", true));

    public static final class Num {
        public final Vec3d pos;
        public final float amount;
        public final long born = System.currentTimeMillis();
        Num(Vec3d p, float a) { pos = p; amount = a; }
    }

    public final List<Num> nums = new ArrayList<>();
    private final Random rnd = new Random();

    public DamageNumbers() {
        super("DamageNumbers", "Всплывающие цифры урона над целью.", Category.RENDER);
    }

    public void spawn(net.minecraft.entity.LivingEntity e, float amount) {
        if (amount > 0 || heal.on()) {
            nums.add(new Num(e.getPos().add((rnd.nextDouble() - 0.5) * 0.6, e.getHeight() + 0.2, (rnd.nextDouble() - 0.5) * 0.6), amount));
        }
    }

    @Override
    public void onTick() {
        long life = (long) (lifetime.get() * 1000);
        nums.removeIf(n -> System.currentTimeMillis() - n.born > life);
    }
}
