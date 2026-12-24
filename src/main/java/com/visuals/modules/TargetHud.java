package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.NumberSetting;

public class TargetHud extends Module {
    public final NumberSetting x = add(new NumberSetting("X Offset", 20, -400, 400, 1));
    public final NumberSetting y = add(new NumberSetting("Y Offset", 20, -300, 300, 1));
    public final NumberSetting showTime = add(new NumberSetting("Show Time", 3.0, 1.0, 10.0, 0.5));
    public final BoolSetting head = add(new BoolSetting("Player Head", true));
    public final BoolSetting gradientBar = add(new BoolSetting("Gradient Bar", true));

    public TargetHud() {
        super("TargetHUD", "Ник, здоровье и дистанция до цели, которую вы ударили.", Category.HUD);
    }
}
