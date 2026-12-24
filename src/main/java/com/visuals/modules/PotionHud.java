package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class PotionHud extends Module {
    public final NumberSetting x = add(new NumberSetting("X", 6, 0, 1000, 1));
    public final NumberSetting y = add(new NumberSetting("Y", 40, 0, 600, 1));

    public PotionHud() {
        super("PotionHUD", "Rounded list of active potion effects with timers.", Category.HUD);
    }
}
