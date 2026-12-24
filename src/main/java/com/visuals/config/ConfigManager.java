package com.visuals.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.visuals.VisualsClient;
import com.visuals.gui.ClickGuiScreen;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.setting.Setting;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visuals.json");

    private ConfigManager() {}

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(FILE, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonObject modules = root.has("modules") ? root.getAsJsonObject("modules") : new JsonObject();
            for (Module m : ModuleManager.all()) {
                if (!modules.has(m.getName())) continue;
                JsonObject mo = modules.getAsJsonObject(m.getName());
                if (mo.has("enabled") && m.isToggleable()) m.setEnabled(mo.get("enabled").getAsBoolean());
                if (mo.has("key")) m.setKey(mo.get("key").getAsInt());
                if (mo.has("settings")) {
                    JsonObject so = mo.getAsJsonObject("settings");
                    for (Setting<?> s : m.getSettings()) if (so.has(s.getName())) {
                        try { s.load(so.get(s.getName())); } catch (Exception ignored) {}
                    }
                }
            }
            if (root.has("gui")) ClickGuiScreen.loadState(root.getAsJsonObject("gui"));
        } catch (Exception e) {
            VisualsClient.LOGGER.error("Failed to load visuals config", e);
        }
    }

    public static void save() {
        try {
            JsonObject root = new JsonObject();
            JsonObject modules = new JsonObject();
            for (Module m : ModuleManager.all()) {
                JsonObject mo = new JsonObject();
                mo.addProperty("enabled", m.isEnabled());
                mo.addProperty("key", m.getKey());
                JsonObject so = new JsonObject();
                for (Setting<?> s : m.getSettings()) so.add(s.getName(), s.save());
                mo.add("settings", so);
                modules.add(m.getName(), mo);
            }
            root.add("modules", modules);
            root.add("gui", ClickGuiScreen.saveState());
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(root), StandardCharsets.UTF_8);
        } catch (Exception e) {
            VisualsClient.LOGGER.error("Failed to save visuals config", e);
        }
    }
}
