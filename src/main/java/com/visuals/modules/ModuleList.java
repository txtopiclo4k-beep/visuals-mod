package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.ModeSetting;

public class ModuleList extends Module {
    public final ModeSetting colorMode = add(new ModeSetting("Color", "Accent", "Accent", "Rainbow", "White"));
    public final BoolSetting background = add(new BoolSetting("Background", true));
    public final BoolSetting sideBar = add(new BoolSetting("Side Bar", true));

    public ModuleList() {
        super("ModuleList", "Animated list of enabled modules in the top-right corner.", Category.HUD);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }
}
