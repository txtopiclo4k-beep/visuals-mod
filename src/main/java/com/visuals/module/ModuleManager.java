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
    public static ChinaHat chinaHat;
    public static Halo halo;
    public static Trails trails;
    public static Breadcrumbs breadcrumbs;
    public static HitMarker hitMarker;
    public static DamageNumbers damageNumbers;
    public static KillEffect killEffect;
    public static BlockOutline blockOutline;
    public static Fullbright fullbright;
    public static RenderFix renderFix;
    public static Optimization optimization;
    public static Zoom zoom;
    public static Freelook freelook;
    public static Watermark watermark;
    public static ModuleList moduleList;
    public static TargetHud targetHud;
    public static Crosshair crosshair;
    public static PotionHud potionHud;
    public static Keystrokes keystrokes;
    public static ArmorHud armorHud;
    public static Coordinates coordinates;
    public static Speedometer speedometer;
    public static CpsCounter cps;
    public static Clock clock;
    public static InventoryHud inventoryHud;
    public static Compass compass;
    public static ServerInfo serverInfo;
    public static SessionStats sessionStats;
    public static TotemCounter totemCounter;
    public static CooldownBar cooldownBar;
    public static FpsGraph fpsGraph;
    public static NoWeather noWeather;
    public static TimeChanger timeChanger;
    public static NoRender noRender;
    public static Ambience ambience;
    public static ViewModel viewModel;
    public static SwingSpeed swingSpeed;
    public static Animations animations;
    public static Notifications notifications;
    public static HitSound hitSound;
    public static TotemPops totemPops;
    public static DurabilityAlert durabilityAlert;
    public static ChatTimestamps chatTimestamps;

    private ModuleManager() {}

    public static void init() {
        clickGui = add(new ClickGui());
        hitParticles = add(new HitParticles());
        jumpCircles = add(new JumpCircles());
        targetCircle = add(new TargetCircle());
        chinaHat = add(new ChinaHat());
        halo = add(new Halo());
        trails = add(new Trails());
        breadcrumbs = add(new Breadcrumbs());
        hitMarker = add(new HitMarker());
        damageNumbers = add(new DamageNumbers());
        killEffect = add(new KillEffect());
        blockOutline = add(new BlockOutline());
        fullbright = add(new Fullbright());
        zoom = add(new Zoom());
        freelook = add(new Freelook());
        watermark = add(new Watermark());
        moduleList = add(new ModuleList());
        targetHud = add(new TargetHud());
        crosshair = add(new Crosshair());
        potionHud = add(new PotionHud());
        keystrokes = add(new Keystrokes());
        armorHud = add(new ArmorHud());
        coordinates = add(new Coordinates());
        speedometer = add(new Speedometer());
        cps = add(new CpsCounter());
        clock = add(new Clock());
        inventoryHud = add(new InventoryHud());
        compass = add(new Compass());
        serverInfo = add(new ServerInfo());
        sessionStats = add(new SessionStats());
        totemCounter = add(new TotemCounter());
        cooldownBar = add(new CooldownBar());
        fpsGraph = add(new FpsGraph());
        noWeather = add(new NoWeather());
        timeChanger = add(new TimeChanger());
        noRender = add(new NoRender());
        ambience = add(new Ambience());
        renderFix = add(new RenderFix());
        optimization = add(new Optimization());
        viewModel = add(new ViewModel());
        swingSpeed = add(new SwingSpeed());
        animations = add(new Animations());
        notifications = add(new Notifications());
        hitSound = add(new HitSound());
        totemPops = add(new TotemPops());
        durabilityAlert = add(new DurabilityAlert());
        chatTimestamps = add(new ChatTimestamps());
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
