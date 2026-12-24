package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.ModeSetting;
import com.visuals.setting.NumberSetting;

public class Crosshair extends Module {
    public final ModeSetting style = add(new ModeSetting("Форма", "Cross", "Cross", "Dot", "Circle", "Cross+Dot"));
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFFFFF));
    public final NumberSetting length = add(new NumberSetting("Длина", 4, 1, 12, 0.5));
    public final NumberSetting gap = add(new NumberSetting("Отступ", 2, 0, 10, 0.5));
    public final NumberSetting thickness = add(new NumberSetting("Толщина", 1, 0.5, 4, 0.5));
    public final BoolSetting dynamic = add(new BoolSetting("Динамический отступ", true));
    public final BoolSetting outline = add(new BoolSetting("Обводка", true));

    public Crosshair() {
        super("Crosshair", "Свой прицел вместо обычного, с настройкой формы и цвета.", Category.HUD);
    }
}
