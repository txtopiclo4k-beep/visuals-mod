package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;

public class NoRender extends Module {
    public final BoolSetting fire = add(new BoolSetting("Fire Overlay", true));
    public final BoolSetting hurtCam = add(new BoolSetting("Hurt Camera", true));
    public final BoolSetting effectIcons = add(new BoolSetting("Vanilla Effects", false));

    public NoRender() {
        super("NoRender", "Hides annoying overlays: fire on screen, hurt camera shake, effect icons.", Category.WORLD);
    }
}
