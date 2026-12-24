package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;

public class HitMarker extends Module {
    public final ColorSetting color = add(new ColorSetting("Цвет", 0xFFFFFFFF));
    public final BoolSetting critColor = add(new BoolSetting("Акцент при крите", true));
    public final NumberSetting size = add(new NumberSetting("Размер", 5, 2, 12, 0.5));
    public final NumberSetting time = add(new NumberSetting("Время", 0.35, 0.1, 1.0, 0.05));
    public long lastHit;
    public boolean lastCrit;

    public HitMarker() {
        super("HitMarker", "Крестик вокруг прицела при попадании, как в шутерах.", Category.RENDER);
    }

    public void onHit() {
        lastHit = System.currentTimeMillis();
        lastCrit = mc.player != null && mc.player.fallDistance > 0 && !mc.player.isOnGround();
    }
}
