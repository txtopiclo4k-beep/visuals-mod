package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import com.visuals.util.Anim;

public class Zoom extends Module {
    public final NumberSetting level = add(new NumberSetting("Приближение", 4, 1.5, 12, 0.5));
    public final BoolSetting scroll = add(new BoolSetting("Колесо мыши", true));
    public final BoolSetting smooth = add(new BoolSetting("Плавно", true));
    public final BoolSetting sensitivity = add(new BoolSetting("Медленная мышь", true));
    public boolean held;
    public double scrollMul = 1;
    private final Anim anim = new Anim(1f, 12f);

    public Zoom() {
        super("Zoom", "Приближение камеры, пока зажата клавиша зума (по умолчанию C).", Category.RENDER);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }

    public float factor() {
        if (!isEnabled()) return 1f;
        float target = held ? (float) (1.0 / (level.get() * scrollMul)) : 1f;
        if (!smooth.on()) { anim.set(target); return target; }
        return anim.target(target).get();
    }

    public void onScroll(double v) {
        scrollMul = Math.max(0.3, Math.min(4, scrollMul * (v > 0 ? 1.15 : 1 / 1.15)));
    }
}
