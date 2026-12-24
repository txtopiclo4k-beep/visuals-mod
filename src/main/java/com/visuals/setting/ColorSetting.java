package com.visuals.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.visuals.util.ColorUtil;

/** Colour stored as HSB + alpha, with optional rainbow cycling. */
public class ColorSetting extends Setting<Integer> {
    public float hue, sat, bri;
    public int alpha;
    public boolean rainbow;

    public ColorSetting(String name, int argb) {
        super(name, argb);
        setFromArgb(argb);
    }

    private void setFromArgb(int argb) {
        float[] hsb = java.awt.Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);
        hue = hsb[0]; sat = hsb[1]; bri = hsb[2];
        alpha = (argb >>> 24) & 0xFF;
    }

    @Override
    public Integer get() {
        if (rainbow) {
            int c = ColorUtil.rainbow(0, 1f, Math.max(0.5f, sat), Math.max(0.6f, bri));
            return (alpha << 24) | (c & 0xFFFFFF);
        }
        return ColorUtil.hsb(hue, sat, bri, alpha);
    }

    /** Colour with a time offset (for waves in lists). */
    public int get(long offsetMs) {
        if (!rainbow) return get();
        int c = ColorUtil.rainbow(offsetMs, 1f, Math.max(0.5f, sat), Math.max(0.6f, bri));
        return (alpha << 24) | (c & 0xFFFFFF);
    }

    @Override public void set(Integer v) { setFromArgb(v); }

    @Override public void reset() { super.reset(); setFromArgb(value); rainbow = false; }

    @Override
    public JsonElement save() {
        JsonObject o = new JsonObject();
        o.addProperty("h", hue); o.addProperty("s", sat); o.addProperty("b", bri);
        o.addProperty("a", alpha); o.addProperty("rainbow", rainbow);
        return o;
    }

    @Override
    public void load(JsonElement e) {
        if (!e.isJsonObject()) return;
        JsonObject o = e.getAsJsonObject();
        if (o.has("h")) hue = o.get("h").getAsFloat();
        if (o.has("s")) sat = o.get("s").getAsFloat();
        if (o.has("b")) bri = o.get("b").getAsFloat();
        if (o.has("a")) alpha = o.get("a").getAsInt();
        if (o.has("rainbow")) rainbow = o.get("rainbow").getAsBoolean();
    }
}
