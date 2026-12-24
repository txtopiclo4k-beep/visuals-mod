package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

/**
 * Workarounds for phone renderers (VirGL, GL4ES, Zink, ANGLE). Those often give a low-precision
 * depth buffer, so water and clouds flicker and show through blocks. Moving the near clip plane
 * away from the camera and shortening the far plane gives the depth buffer much more precision.
 */
public class RenderFix extends Module {
    public final NumberSetting near = add(new NumberSetting("Ближняя плоскость", 0.2, 0.05, 0.3, 0.01));
    public final NumberSetting far = add(new NumberSetting("Дальность глубины", 0.6, 0.3, 1.0, 0.05));
    public final BoolSetting noClouds = add(new BoolSetting("Убрать облака", true));
    public final BoolSetting softClip = add(new BoolSetting("Совместимое меню", true));
    public final BoolSetting autoDone = add(new BoolSetting("auto.done", false)).visibleWhen(() -> false);

    public RenderFix() {
        super("RenderFix", "Фикс мерцания воды и облаков сквозь блоки на телефонах (VirGL и др.).", Category.WORLD);
    }

    /** Set once at startup from the GL renderer string. */
    public static boolean phoneRenderer = false;

    public static boolean detect(String renderer) {
        String r = renderer == null ? "" : renderer.toLowerCase(java.util.Locale.ROOT);
        return r.contains("virgl") || r.contains("gl4es") || r.contains("zink") || r.contains("angle")
                || r.contains("mobileglues") || r.contains("adreno") || r.contains("mali")
                || r.contains("powervr") || r.contains("xclipse") || r.contains("freedreno") || r.contains("turnip");
    }

    public boolean active() { return isEnabled(); }
}
