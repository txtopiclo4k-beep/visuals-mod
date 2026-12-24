package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.BoolSetting;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.ModeSetting;
import com.visuals.setting.NumberSetting;

/** "Интерфейс": look of the menu and HUD. */
public class ClickGui extends Module {
    public final ModeSetting theme = add(new ModeSetting("Тема", "Графит", "Графит", "Тёплый", "Чернила", "Светлый", "Свой"));
    public final ColorSetting customBg = add(new ColorSetting("Фон", 0xFF141415)).visibleWhen(() -> theme.is("Свой"));
    public final ColorSetting customSurface = add(new ColorSetting("Поверхность", 0xFF232325)).visibleWhen(() -> theme.is("Свой"));
    public final ColorSetting customText = add(new ColorSetting("Текст", 0xFFEDEDED)).visibleWhen(() -> theme.is("Свой"));
    public final ModeSetting accentMode = add(new ModeSetting("Акцент", "Из темы", "Из темы", "Свой")).visibleWhen(() -> !theme.is("Свой"));
    public final ColorSetting accent = add(new ColorSetting("Цвет акцента", 0xFFF5A524)).visibleWhen(() -> theme.is("Свой") || accentMode.is("Свой"));
    public final ModeSetting font = add(new ModeSetting("Шрифт", "Golos", "Golos", "Manrope", "Rubik", "JetBrains Mono", "Minecraft"));
    public final BoolSetting hudFont = add(new BoolSetting("Шрифт в HUD", true));
    public final NumberSetting radius = add(new NumberSetting("Скругление", 6, 0, 10, 0.5));
    public final NumberSetting scale = add(new NumberSetting("Масштаб меню", 1.0, 0.6, 1.6, 0.05));
    public final NumberSetting animSpeed = add(new NumberSetting("Скорость анимаций", 1.0, 0.3, 3.0, 0.1));
    public final NumberSetting dim = add(new NumberSetting("Затемнение фона", 110, 0, 220, 5));
    public final NumberSetting hudOpacity = add(new NumberSetting("Прозрачность HUD", 0.85, 0.2, 1.0, 0.05));
    public final BoolSetting descriptions = add(new BoolSetting("Описания модулей", true));
    public final BoolSetting sounds = add(new BoolSetting("Звук кликов", true));
    public final BoolSetting pauseButton = add(new BoolSetting("Кнопка в меню паузы", true));

    public ClickGui() {
        super("Интерфейс", "Тема, цвета, шрифт, скругление и масштаб меню и HUD.", Category.CLIENT);
        setEnabled(true);
    }

    @Override public boolean isToggleable() { return false; }
    @Override public boolean showInList() { return false; }
}
