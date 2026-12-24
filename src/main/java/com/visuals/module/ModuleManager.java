package com.visuals.module;

import com.visuals.modules.*;

import java.util.ArrayList;
import java.util.List;

public final class ModuleManager {
    private static final List<Module> MODULES = new ArrayList<>();

    public static ClickGui clickGui;
    public static HitParticles hitParticles;
    public static JumpCircles jumpCircles;
    public static TargetCircle targetCircle;
    public static Watermark watermark;
    public static ModuleList moduleList;
    public static TargetHud targetHud;
    public static Crosshair crosshair;
    public static PotionHud potionHud;
    public static NoWeather noWeather;
    public static TimeChanger timeChanger;
    public static NoRender noRender;
    public static ViewModel viewModel;
    public static SwingSpeed swingSpeed;

    private ModuleManager() {}

    public static void init() {
        clickGui = add(new ClickGui());
        hitParticles = add(new HitParticles());
        jumpCircles = add(new JumpCircles());
        targetCircle = add(new TargetCircle());
        watermark = add(new Watermark());
        moduleList = add(new ModuleList());
        targetHud = add(new TargetHud());
        crosshair = add(new Crosshair());
        potionHud = add(new PotionHud());
        noWeather = add(new NoWeather());
        timeChanger = add(new TimeChanger());
        noRender = add(new NoRender());
        viewModel = add(new ViewModel());
        swingSpeed = add(new SwingSpeed());
    }

    private static <M extends Module> M add(M m) {
        MODULES.add(m);
        return m;
    }

    public static List<Module> all() { return MODULES; }

    public static List<Module> of(Category c) {
        List<Module> out = new ArrayList<>();
        for (Module m : MODULES) if (m.getCategory() == c) out.add(m);
        return out;
    }

    public static Module byName(String name) {
        for (Module m : MODULES) if (m.getName().equalsIgnoreCase(name)) return m;
        return null;
    }
}
