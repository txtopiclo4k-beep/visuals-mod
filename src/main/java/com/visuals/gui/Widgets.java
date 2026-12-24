package com.visuals.gui;

import com.visuals.module.ModuleManager;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.util.InputUtil;
import net.minecraft.sound.SoundEvents;
import org.lwjgl.glfw.GLFW;

/** Small shared drawing pieces: keycaps, switches, click sound. */
public final class Widgets {
    private Widgets() {}

    /** A keyboard keycap: deep fill, hairline border and a 1px "bottom" edge. Returns its width. */
    public static float keycap(DrawContext ctx, String label, float x, float y, boolean active) {
        float w = Math.max(14, Render2D.width(label) + 10), h = 13;
        int border = active ? Theme.accent() : ColorUtil.lerp(Theme.deep(), Theme.text(), Theme.light() ? 0.22f : 0.16f);
        Render2D.roundRect(ctx, x, y, w, h + 1, 3.5f, border);
        Render2D.roundRect(ctx, x + 0.75f, y + 0.75f, w - 1.5f, h - 1.25f, 3f, Theme.deep());
        Render2D.text(ctx, label, x + (w - Render2D.width(label)) / 2f, y + 3, active ? Theme.text() : Theme.text2(), false);
        return w;
    }

    public static float keycapWidth(String label) {
        return Math.max(14, Render2D.width(label) + 10);
    }

    /** Switch track 20x11; k is 0..1 animated state. */
    public static void toggle(DrawContext ctx, float x, float y, float k, float hover) {
        float w = 20, h = 11;
        int off = ColorUtil.lerp(Theme.raised(), Theme.text(), Theme.light() ? 0.14f : 0.10f);
        Render2D.roundRect(ctx, x, y, w, h, h / 2f, ColorUtil.lerp(off, Theme.accent(), k));
        float r = h / 2f - 1.5f + 0.3f * hover;
        int knob = ColorUtil.lerp(Theme.light() ? 0xFFFFFFFF : 0xFFD6D6DA, Theme.onAccent() == 0xFFFFFFFF ? 0xFFFFFFFF : 0xFF141415, k);
        Render2D.circle(ctx, x + h / 2f + (w - h) * k, y + h / 2f, r, knob);
    }

    public static void click() {
        if (ModuleManager.clickGui == null || !ModuleManager.clickGui.sounds.on()) return;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK.value(), 1.6f, 0.25f));
    }

    public static String keyName(int key) {
        if (key < 0) return "Нет";
        return switch (key) {
            case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RShift";
            case GLFW.GLFW_KEY_LEFT_SHIFT -> "LShift";
            case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCtrl";
            case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCtrl";
            case GLFW.GLFW_KEY_LEFT_ALT -> "LAlt";
            case GLFW.GLFW_KEY_RIGHT_ALT -> "RAlt";
            case GLFW.GLFW_KEY_SPACE -> "Space";
            case GLFW.GLFW_KEY_TAB -> "Tab";
            case GLFW.GLFW_KEY_CAPS_LOCK -> "Caps";
            default -> {
                String n = InputUtil.fromKeyCode(key, 0).getLocalizedText().getString();
                yield n.length() > 8 ? n.substring(0, 8) : n;
            }
        };
    }
}
