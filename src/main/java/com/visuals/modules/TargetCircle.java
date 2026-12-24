package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.NumberSetting;

public class TargetCircle extends Module {
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFF5A524));
    public final NumberSetting speed = add(new NumberSetting("Скорость", 1.0, 0.2, 3.0, 0.1));
    public final NumberSetting thickness = add(new NumberSetting("Толщина", 0.06, 0.02, 0.3, 0.01));

    public TargetCircle() {
        super("TargetCircle", "Кольцо, которое ездит вверх-вниз вокруг цели.", Category.RENDER);
    }
}
