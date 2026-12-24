package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class ChinaHat extends Module {
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xB4F5A524));
    public final BoolSetting rainbow = add(new BoolSetting("Переливание", false));
    public final NumberSetting radius = add(new NumberSetting("Радиус", 0.65, 0.3, 1.2, 0.05));
    public final NumberSetting height = add(new NumberSetting("Высота", 0.3, 0.1, 0.8, 0.05));
    public final BoolSetting others = add(new BoolSetting("Другим игрокам", false));
    public final BoolSetting firstPerson = add(new BoolSetting("От первого лица", false));

    public ChinaHat() {
        super("ChinaHat", "Конусная шляпа над головой (видно с камеры от третьего лица).", Category.RENDER);
    }
}
