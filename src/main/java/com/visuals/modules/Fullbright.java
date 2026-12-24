package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class Fullbright extends Module {
    public final NumberSetting gamma = add(new NumberSetting("Яркость", 10, 1, 15, 0.5));

    public Fullbright() {
        super("Fullbright", "Максимальная яркость: видно в пещерах и ночью.", Category.RENDER);
    }
}
