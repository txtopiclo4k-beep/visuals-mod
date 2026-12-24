package com.visuals.module;

import com.visuals.setting.Setting;
import net.minecraft.client.MinecraftClient;

import java.util.ArrayList;
import java.util.List;

public abstract class Module {
    protected static final MinecraftClient mc = MinecraftClient.getInstance();

    private final String name;
    private final String description;
    private final Category category;
    private boolean enabled;
    private final List<Setting<?>> settings = new ArrayList<>();
    /** GLFW key code that toggles the module, -1 = none. */
    private int key = -1;

    protected Module(String name, String description, Category category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    protected <S extends Setting<?>> S add(S s) {
        settings.add(s);
        return s;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public List<Setting<?>> getSettings() { return settings; }
    public boolean isEnabled() { return enabled; }
    public int getKey() { return key; }
    public void setKey(int k) { key = k; }

    public void setEnabled(boolean e) {
        if (enabled == e) return;
        enabled = e;
        if (e) onEnable(); else onDisable();
        com.visuals.modules.Notifications.onToggle(this);
    }

    public void toggle() { setEnabled(!enabled); }

    /** Whether the module can be switched off (ClickGUI theme can't). */
    public boolean isToggleable() { return true; }

    /** Shown in the module list HUD. */
    public boolean showInList() { return true; }

    protected void onEnable() {}
    protected void onDisable() {}
    public void onTick() {}
}
