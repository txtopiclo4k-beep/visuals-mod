package com.visuals.util;

import com.visuals.module.ModuleManager;
import com.visuals.modules.ClickGui;

/** Colour tokens for the menu and HUD. Resolved from the Interface module every frame. */
public final class Theme {
    private Theme() {}

    private static ClickGui c() { return ModuleManager.clickGui; }

    // preset ramps: bg, card, raised, deep, text, text2, text3, accent
    private static final int[][] PRESETS = {
            {0xFF141415, 0xFF19191B, 0xFF232325, 0xFF0F0F10, 0xFFEDEDED, 0xFFA1A1A6, 0xFF85858B, 0xFFF5A524}, // Графит
            {0xFF16130F, 0xFF1C1814, 0xFF27221C, 0xFF100E0B, 0xFFF2ECE2, 0xFFB3A998, 0xFF8C8373, 0xFFE8794A}, // Тёплый
            {0xFF0F1216, 0xFF141820, 0xFF1C222C, 0xFF0B0D10, 0xFFE6EAF0, 0xFF9AA3B2, 0xFF7A8394, 0xFF3FB6A8}, // Чернила
            {0xFFF4F3F0, 0xFFFBFAF8, 0xFFEAE8E3, 0xFFE2E0DA, 0xFF1B1B1A, 0xFF5E5D59, 0xFF84827C, 0xFFC2410C}, // Светлый
    };

    private static int[] preset() {
        return switch (c().theme.get()) {
            case "Тёплый" -> PRESETS[1];
            case "Чернила" -> PRESETS[2];
            case "Светлый" -> PRESETS[3];
            default -> PRESETS[0];
        };
    }

    public static boolean custom() { return c().theme.is("Свой"); }

    public static boolean light() {
        return luminance(bg()) > 0.5f;
    }

    public static int bg() {
        return custom() ? 0xFF000000 | (c().customBg.get() & 0xFFFFFF) : preset()[0];
    }

    public static int card() {
        return custom() ? shift(bg(), 0.035f) : preset()[1];
    }

    public static int raised() {
        return custom() ? 0xFF000000 | (c().customSurface.get() & 0xFFFFFF) : preset()[2];
    }

    public static int deep() {
        return custom() ? shift(bg(), -0.03f) : preset()[3];
    }

    public static int text() {
        return custom() ? 0xFF000000 | (c().customText.get() & 0xFFFFFF) : preset()[4];
    }

    public static int text2() {
        return custom() ? ColorUtil.lerp(text(), bg(), 0.35f) : preset()[5];
    }

    public static int text3() {
        return custom() ? ColorUtil.lerp(text(), bg(), 0.48f) : preset()[6];
    }

    /** Hairline: text at 8% (12% on light themes). */
    public static int line() {
        return Render2D.withAlpha(text(), light() ? 0.12f : 0.08f);
    }

    public static int accent() {
        return accent(0);
    }

    public static int accent(long offset) {
        if (c().accentMode.is("Свой") || custom()) return 0xFF000000 | (c().accent.get(offset) & 0xFFFFFF);
        return preset()[7];
    }

    /** Text colour readable on the accent fill. */
    public static int onAccent() {
        return luminance(accent()) > 0.55f ? 0xFF141415 : 0xFFFFFFFF;
    }

    /** HUD panel background with the user's opacity. */
    public static int hudBg() {
        return Render2D.withAlpha(bg(), c().hudOpacity.f());
    }

    public static float radius() { return c().radius.f(); }

    public static float luminance(int col) {
        return 0.2126f * ColorUtil.r(col) + 0.7152f * ColorUtil.g(col) + 0.0722f * ColorUtil.b(col);
    }

    private static int shift(int col, float amt) {
        return amt >= 0 ? ColorUtil.lerp(col, 0xFFFFFFFF, amt) : ColorUtil.lerp(col, 0xFF000000, -amt);
    }
}
