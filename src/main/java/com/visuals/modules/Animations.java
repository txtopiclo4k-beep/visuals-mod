package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class Animations extends Module {
    public final ModeSetting mode = add(new ModeSetting("Стиль", "Плавный", "Плавный", "Вращение", "Укол", "Слайд", "Рубка"));
    public final NumberSetting strength = add(new NumberSetting("Сила", 1.0, 0.2, 2.0, 0.1));
    public final BoolSetting offhand = add(new BoolSetting("Левая рука", false));

    public Animations() {
        super("Animations", "Другие анимации удара предметом в руке.", Category.HAND);
    }
}
