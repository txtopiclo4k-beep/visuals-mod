package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class TimeChanger extends Module {
    public final NumberSetting time = add(new NumberSetting("Время", 6000, 0, 24000, 100));

    public TimeChanger() {
        super("TimeChanger", "Своё время суток: небо, солнце, луна (только визуально).", Category.WORLD);
    }
}
