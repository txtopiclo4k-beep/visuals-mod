package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.ModeSetting;
import com.visuals.setting.NumberSetting;

public class ClickGui extends Module {
    public final ColorSetting accent = add(new ColorSetting("Accent", 0xFF8B5CF6));
    public final ModeSetting theme = add(new ModeSetting("Theme", "Dark", "Dark", "Midnight", "Light"));
    public final NumberSetting radius = add(new NumberSetting("Rounding", 6, 0, 12, 0.5));
    public final NumberSetting animSpeed = add(new NumberSetting("Anim Speed", 1.0, 0.3, 3.0, 0.1));
    public final ModeSetting openAnim = add(new ModeSetting("Open Anim", "Zoom", "Zoom", "Slide", "Fade"));
    public final NumberSetting dim = add(new NumberSetting("Background", 120, 0, 220, 5));
    public final BoolSetting ripple = add(new BoolSetting("Click Ripple", true));
    public final BoolSetting descriptions = add(new BoolSetting("Descriptions", true));

    public ClickGui() {
        super("ClickGUI", "Menu appearance: colours, rounding and animations. Opens on Right Shift.", Category.CLIENT);
        setEnabled(true);
    }

    @Override public boolean isToggleable() { return false; }
    @Override public boolean showInList() { return false; }

    public int panelBg() {
        return switch (theme.get()) {
            case "Light" -> 0xF0F4F4F8;
            case "Midnight" -> 0xF00B1020;
            default -> 0xF0141418;
        };
    }

    public int buttonBg() {
        return switch (theme.get()) {
            case "Light" -> 0xFFE4E4EC;
            case "Midnight" -> 0xFF161D33;
            default -> 0xFF1E1E24;
        };
    }

    public int text() {
        return theme.is("Light") ? 0xFF1A1A22 : 0xFFEDEDF2;
    }

    public int subText() {
        return theme.is("Light") ? 0xFF5A5A66 : 0xFF9A9AA8;
    }
}
