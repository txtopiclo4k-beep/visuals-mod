package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;

public class ViewModel extends Module {
    public final NumberSetting mainX = add(new NumberSetting("Main X", 0, -1, 1, 0.05));
    public final NumberSetting mainY = add(new NumberSetting("Main Y", 0, -1, 1, 0.05));
    public final NumberSetting mainZ = add(new NumberSetting("Main Z", 0, -1, 1, 0.05));
    public final NumberSetting mainScale = add(new NumberSetting("Main Scale", 1, 0.3, 2, 0.05));
    public final NumberSetting offX = add(new NumberSetting("Off X", 0, -1, 1, 0.05));
    public final NumberSetting offY = add(new NumberSetting("Off Y", 0, -1, 1, 0.05));
    public final NumberSetting offZ = add(new NumberSetting("Off Z", 0, -1, 1, 0.05));
    public final NumberSetting offScale = add(new NumberSetting("Off Scale", 1, 0.3, 2, 0.05));

    public ViewModel() {
        super("ViewModel", "Moves and scales the items in your hands.", Category.HAND);
    }
}
