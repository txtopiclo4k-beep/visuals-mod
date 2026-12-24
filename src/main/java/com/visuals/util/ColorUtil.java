package com.visuals.util;

import java.awt.Color;

public final class ColorUtil {
    private ColorUtil() {}

    public static int argb(int a, int r, int g, int b) {
        return (a & 0xFF) << 24 | (r & 0xFF) << 16 | (g & 0xFF) << 8 | (b & 0xFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 0xFF) + ((((c2 >>> 24) & 0xFF) - ((c1 >>> 24) & 0xFF)) * t));
        int r = (int) (((c1 >> 16) & 0xFF) + ((((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)) * t));
        int g = (int) (((c1 >> 8) & 0xFF) + ((((c2 >> 8) & 0xFF) - ((c1 >> 8) & 0xFF)) * t));
        int b = (int) ((c1 & 0xFF) + (((c2 & 0xFF) - (c1 & 0xFF)) * t));
        return argb(a, r, g, b);
    }

    public static int hsb(float h, float s, float b, int alpha) {
        int rgb = Color.HSBtoRGB(h, s, b) & 0xFFFFFF;
        return (alpha & 0xFF) << 24 | rgb;
    }

    /** Rainbow colour that shifts over time; offset in ms lets lists form a wave. */
    public static int rainbow(long offsetMs, float speed, float sat, float bri) {
        float hue = ((System.currentTimeMillis() + offsetMs) % (long) (10000 / Math.max(0.1f, speed))) / (10000f / Math.max(0.1f, speed));
        return hsb(hue, sat, bri, 255);
    }

    public static float r(int c) { return ((c >> 16) & 0xFF) / 255f; }
    public static float g(int c) { return ((c >> 8) & 0xFF) / 255f; }
    public static float b(int c) { return (c & 0xFF) / 255f; }
    public static float a(int c) { return ((c >>> 24) & 0xFF) / 255f; }

    public static int darker(int c, float f) {
        return argb((c >>> 24) & 0xFF, (int) (((c >> 16) & 0xFF) * f), (int) (((c >> 8) & 0xFF) * f), (int) ((c & 0xFF) * f));
    }
}
