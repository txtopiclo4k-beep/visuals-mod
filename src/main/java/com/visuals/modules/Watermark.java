package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.NumberSetting;

public class Watermark extends Module {
    public final BoolSetting fps = add(new BoolSetting("FPS", true));
    public final BoolSetting ping = add(new BoolSetting("Ping", true));
    public final BoolSetting time = add(new BoolSetting("Time", true));
    public final BoolSetting coords = add(new BoolSetting("Coords", false));
    public final NumberSetting x = add(new NumberSetting("X", 6, 0, 1000, 1));
    public final NumberSetting y = add(new NumberSetting("Y", 6, 0, 600, 1));

    public Watermark() {
        super("Watermark", "Rounded info bar with client name, FPS, ping and time.", Category.HUD);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }
}
