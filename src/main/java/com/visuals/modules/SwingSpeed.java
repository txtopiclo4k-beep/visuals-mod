package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class SwingSpeed extends Module {
    public final NumberSetting duration = add(new NumberSetting("Длительность", 12, 2, 30, 1));

    public SwingSpeed() {
        super("SwingSpeed", "Скорость анимации взмаха рукой (6 = как в ванилле).", Category.HAND);
    }
}
