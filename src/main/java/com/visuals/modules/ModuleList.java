package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import java.util.*;

public class ModuleList extends HudModule {

    public final ModeSetting colorMode = add(new ModeSetting("Цвет", "Акцент", "Акцент", "Радуга", "Текст"));
    public final BoolSetting background = add(new BoolSetting("Фон", true));
    public final BoolSetting sideBar = add(new BoolSetting("Полоска", true));
    private final Map<Module, Anim> anims = new HashMap<>();

    public ModuleList() {
        super("ModuleList", "Список включённых модулей в углу экрана.", 1.0, 0.0);
    }

    @Override public boolean showInList() { return false; }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        List<Module> mods = new ArrayList<>();
        for (Module m : ModuleManager.all()) {
            if (!m.showInList()) continue;
            Anim a = anims.computeIfAbsent(m, k -> new Anim(0f, 12f));
            a.target(m.isEnabled() ? 1f : 0f);
            if (m.isEnabled() || a.peek() > 0.01f) mods.add(m);
        }
        mods.sort(Comparator.comparingInt((Module m) -> Render2D.width(m.getName())).reversed());
        float maxW = 40;
        for (Module m : mods) maxW = Math.max(maxW, Render2D.width(m.getName()) + 12);
        boolean right = rightSide();
        float yy = y + 2;
        int i = 0;
        for (Module m : mods) {
            float t = anims.get(m).get();
            if (t <= 0.01f) continue;
            String n = m.getName();
            float w = Render2D.width(n) + 12;
            float slide = (1f - Anim.easeOutCubic(t)) * (w + 6);
            float rx = right ? x + maxW - w + slide : x - slide;
            int color = switch (colorMode.get()) {
                case "Радуга" -> ColorUtil.rainbow(i * 150L, 1f, 0.6f, 1f);
                case "Текст" -> Theme.text();
                default -> Theme.accent(i * 150L);
            };
            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = old * t;
            if (background.on()) Render2D.roundRect(ctx, rx, yy, w, 13, Math.min(4, Theme.radius()), Theme.hudBg());
            if (sideBar.on()) Render2D.roundRect(ctx, right ? rx + w - 2.5f : rx + 1, yy + 3, 1.5f, 7, 0.75f, color);
            Render2D.text(ctx, n, rx + 6, yy + 3, colorMode.is("Текст") ? Theme.text() : ColorUtil.lerp(Theme.text(), color, 0.7f), false);
            Render2D.globalAlpha = old;
            yy += 14 * t;
            i++;
        }
        return new float[]{maxW, Math.max(14, yy - y)};
    }
}
