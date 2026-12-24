package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

/** Cuts what costs the most on weak GPUs: far entities, block entities, particles, shadows, biome blend. */
public class Optimization extends Module {
    public final BoolSetting occlusion = add(new BoolSetting("Не рисовать за стенами", true));
    public final BoolSetting behindCull = add(new BoolSetting("Не рисовать за спиной", true));
    public final NumberSetting entityDist = add(new NumberSetting("Дальность мобов", 48, 12, 128, 4));
    public final BoolSetting keepPlayers = add(new BoolSetting("Игроков видно всегда", true));
    public final NumberSetting blockEntityDist = add(new NumberSetting("Дальность сундуков", 32, 8, 64, 4));
    public final NumberSetting particleCut = add(new NumberSetting("Срезать частицы %", 50, 0, 95, 5));
    public final ModeSetting particles = add(new ModeSetting("Частицы", "Меньше", "Как в игре", "Меньше", "Минимум"));
    public final BoolSetting noShadows = add(new BoolSetting("Без теней мобов", true));
    public final BoolSetting noBiomeBlend = add(new BoolSetting("Без смешивания биомов", true));

    public Optimization() {
        super("Optimization", "Умная оптимизация: рисует мобов и сундуки, только когда их видно, режет частицы и тени.", Category.WORLD);
    }
}
