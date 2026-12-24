package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class BlockOutline extends Module {
    public final ColorSetting outline = add(new ColorSetting("Обводка", 0xFFF5A524));
    public final BoolSetting fill = add(new BoolSetting("Заливка", true));
    public final ColorSetting fillColor = add(new ColorSetting("Цвет заливки", 0x30F5A524)).visibleWhen(fill::on);

    public BlockOutline() {
        super("BlockOutline", "Своя обводка и заливка блока, на который вы смотрите.", Category.RENDER);
    }
}
