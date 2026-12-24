package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class SwingSpeed extends Module {
    public final NumberSetting duration = add(new NumberSetting("Duration", 12, 2, 30, 1));

    public SwingSpeed() {
        super("SwingSpeed", "Changes how fast your hand swing animation plays (6 = vanilla).", Category.HAND);
    }
}
