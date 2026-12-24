package com.visuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public class NumberSetting extends Setting<Double> {
    public final double min, max, step;

    public NumberSetting(String name, double def, double min, double max, double step) {
        super(name, def);
        this.min = min; this.max = max; this.step = step;
    }

    public float f() { return value.floatValue(); }
    public int i() { return (int) Math.round(value); }

    @Override
    public void set(Double v) {
        double c = Math.max(min, Math.min(max, v));
        c = Math.round(c / step) * step;
        value = Math.max(min, Math.min(max, c));
    }

    public String display() {
        if (step >= 1) return String.valueOf((long) Math.round(value));
        if (step >= 0.1) return String.format(java.util.Locale.ROOT, "%.1f", value);
        return String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    @Override public JsonElement save() { return new JsonPrimitive(value); }
    @Override public void load(JsonElement e) { if (e.isJsonPrimitive()) set(e.getAsDouble()); }
}
