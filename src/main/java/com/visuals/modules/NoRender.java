package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;

public class NoRender extends Module {
    public final BoolSetting fire = add(new BoolSetting("Огонь на экране", true));
    public final BoolSetting hurtCam = add(new BoolSetting("Тряска от урона", true));
    public final BoolSetting effectIcons = add(new BoolSetting("Иконки эффектов", false));
    public final BoolSetting pumpkin = add(new BoolSetting("Тыква на голове", true));
    public final BoolSetting vignette = add(new BoolSetting("Виньетка", true));
    public final BoolSetting portal = add(new BoolSetting("Эффект портала", true));
    public final BoolSetting nausea = add(new BoolSetting("Тошнота", true));
    public final BoolSetting bossBar = add(new BoolSetting("Полоса босса", false));
    public final BoolSetting scoreboard = add(new BoolSetting("Таблица счёта", false));
    public final BoolSetting totem = add(new BoolSetting("Анимация тотема", false));

    public NoRender() {
        super("NoRender", "Убирает огонь, тряску, тыкву, виньетку, портал, босс-бар и другое.", Category.WORLD);
    }
}
