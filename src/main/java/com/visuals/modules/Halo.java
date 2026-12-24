package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class Halo extends Module {
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFE08A));
    public final NumberSetting radius = add(new NumberSetting("Радиус", 0.32, 0.15, 0.8, 0.01));
    public final NumberSetting thickness = add(new NumberSetting("Толщина", 0.05, 0.02, 0.2, 0.01));
    public final BoolSetting bob = add(new BoolSetting("Покачивание", true));
    public final BoolSetting others = add(new BoolSetting("Другим игрокам", false));

    public Halo() {
        super("Halo", "Светящийся нимб над головой.", Category.RENDER);
    }
}
