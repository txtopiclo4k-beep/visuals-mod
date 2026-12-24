package com.visuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting<String> {
    public final List<String> modes;

    public ModeSetting(String name, String def, String... modes) {
        super(name, def);
        this.modes = Arrays.asList(modes);
    }

    public boolean is(String m) { return value.equals(m); }
    public int index() { return Math.max(0, modes.indexOf(value)); }

    public void cycle(int dir) {
        int i = (index() + dir + modes.size()) % modes.size();
        value = modes.get(i);
    }

    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) {
        if (e.isJsonPrimitive() && modes.contains(e.getAsString())) value = e.getAsString();
    }
}
