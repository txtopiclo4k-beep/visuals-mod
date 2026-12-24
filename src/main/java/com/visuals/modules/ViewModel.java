package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class ViewModel extends Module {
    public final NumberSetting mainX = add(new NumberSetting("Правая X", 0, -1, 1, 0.05));
    public final NumberSetting mainY = add(new NumberSetting("Правая Y", 0, -1, 1, 0.05));
    public final NumberSetting mainZ = add(new NumberSetting("Правая Z", 0, -1, 1, 0.05));
    public final NumberSetting mainScale = add(new NumberSetting("Правая размер", 1, 0.3, 2, 0.05));
    public final NumberSetting offX = add(new NumberSetting("Левая X", 0, -1, 1, 0.05));
    public final NumberSetting offY = add(new NumberSetting("Левая Y", 0, -1, 1, 0.05));
    public final NumberSetting offZ = add(new NumberSetting("Левая Z", 0, -1, 1, 0.05));
    public final NumberSetting offScale = add(new NumberSetting("Левая размер", 1, 0.3, 2, 0.05));

    public ViewModel() {
        super("ViewModel", "Положение и размер предметов в руках.", Category.HAND);
    }
}
