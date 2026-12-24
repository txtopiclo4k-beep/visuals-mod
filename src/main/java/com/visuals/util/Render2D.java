package com.visuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import com.visuals.module.ModuleManager;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Rounded shapes drawn at physical-pixel resolution with soft (anti-aliased) edges.
 * All public methods take GUI-space coordinates.
 */
public final class Render2D {
    /** Global alpha multiplier (used by open/close animations). */
    public static float globalAlpha = 1f;

    private Render2D() {}

    public static double scale() {
        return MinecraftClient.getInstance().getWindow().getScaleFactor();
    }

    public static int withAlpha(int color, float alphaMul) {
        int a = (color >>> 24) & 0xFF;
        a = Math.round(a * Math.max(0f, Math.min(1f, alphaMul)));
        return (a << 24) | (color & 0x00FFFFFF);
    }

    private static int ga(int color) {
        return withAlpha(color, globalAlpha);
    }

    public static void rect(DrawContext ctx, float x, float y, float w, float h, int color) {
        roundRect(ctx, x, y, w, h, 0, color);
    }

    /** Filled rounded rectangle. */
    public static void roundRect(DrawContext ctx, float x, float y, float w, float h, float radius, int color) {
        if (w <= 0 || h <= 0) return;
        color = ga(color);
        if (((color >>> 24) & 0xFF) == 0) return;
        float s = (float) scale();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);

        int X = Math.round(x * s), Y = Math.round(y * s);
        int W = Math.round(w * s), H = Math.round(h * s);
        float R = Math.min(radius * s, Math.min(W, H) / 2f);
        int rows = (int) Math.ceil(R);

        if (rows <= 0) {
            ctx.fill(X, Y, X + W, Y + H, color);
        } else {
            for (int i = 0; i < rows; i++) {
                float dy = R - i - 0.5f;
                float dx = (float) Math.sqrt(Math.max(0, R * R - dy * dy));
                float inset = R - dx;
                int full = (int) Math.ceil(inset);
                float cover = full - inset; // coverage of the edge pixel
                int top = Y + i, bottom = Y + H - 1 - i;
                ctx.fill(X + full, top, X + W - full, top + 1, color);
                if (bottom != top) ctx.fill(X + full, bottom, X + W - full, bottom + 1, color);
                if (full > 0 && cover > 0.02f) {
                    int edge = withAlpha(color, cover);
                    ctx.fill(X + full - 1, top, X + full, top + 1, edge);
                    ctx.fill(X + W - full, top, X + W - full + 1, top + 1, edge);
                    if (bottom != top) {
                        ctx.fill(X + full - 1, bottom, X + full, bottom + 1, edge);
                        ctx.fill(X + W - full, bottom, X + W - full + 1, bottom + 1, edge);
                    }
                }
            }
            if (H - 2 * rows > 0) ctx.fill(X, Y + rows, X + W, Y + H - rows, color);
        }
        ctx.getMatrices().popMatrix();
    }

    /** Rounded outline drawn as two stacked round rects (outer border + inner fill). */
    public static void roundRectOutline(DrawContext ctx, float x, float y, float w, float h, float radius, float thickness, int border, int fill) {
        roundRect(ctx, x, y, w, h, radius, border);
        roundRect(ctx, x + thickness, y + thickness, w - thickness * 2, h - thickness * 2, Math.max(0, radius - thickness), fill);
    }

    public static void circle(DrawContext ctx, float cx, float cy, float r, int color) {
        roundRect(ctx, cx - r, cy - r, r * 2, r * 2, r, color);
    }

    /** Horizontal gradient made of thin vertical stripes (clipped to a rounded shape is not needed for small bars). */
    public static void hGradient(DrawContext ctx, float x, float y, float w, float h, int left, int right) {
        float s = (float) scale();
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(1f / s, 1f / s);
        int X = Math.round(x * s), Y = Math.round(y * s), W = Math.round(w * s), H = Math.round(h * s);
        for (int i = 0; i < W; i++) {
            int c = ga(ColorUtil.lerp(left, right, W <= 1 ? 0 : i / (float) (W - 1)));
            ctx.fill(X + i, Y, X + i + 1, Y + H, c);
        }
        ctx.getMatrices().popMatrix();
    }

    /** When false (HUD with "Шрифт в HUD" off) text uses the vanilla font. */
    public static boolean useCustomFont = true;

    private static Identifier fontId() {
        if (!useCustomFont || ModuleManager.clickGui == null) return null;
        return switch (ModuleManager.clickGui.font.get()) {
            case "Golos" -> GOLOS;
            case "Manrope" -> MANROPE;
            case "Rubik" -> RUBIK;
            case "JetBrains Mono" -> JBMONO;
            default -> null;
        };
    }

    private static final Identifier GOLOS = Identifier.of("visuals", "golos");
    private static final Identifier MANROPE = Identifier.of("visuals", "manrope");
    private static final Identifier RUBIK = Identifier.of("visuals", "rubik");
    private static final Identifier JBMONO = Identifier.of("visuals", "jbmono");

    public static Text styled(String s) {
        Identifier f = fontId();
        MutableText t = Text.literal(s);
        return f == null ? t : t.setStyle(Style.EMPTY.withFont(f));
    }

    public static void text(DrawContext ctx, String s, float x, float y, int color, boolean shadow) {
        color = ga(color);
        if (((color >>> 24) & 0xFF) < 5 || s == null || s.isEmpty()) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.drawText(tr, styled(s), 0, 0, color, shadow);
        ctx.getMatrices().popMatrix();
    }

    /** Text scaled around its top-left corner. */
    public static void text(DrawContext ctx, String s, float x, float y, int color, boolean shadow, float scale) {
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x, y);
        ctx.getMatrices().scale(scale, scale);
        text(ctx, s, 0, 0, color, shadow);
        ctx.getMatrices().popMatrix();
    }

    public static void textCentered(DrawContext ctx, String s, float cx, float y, int color, boolean shadow) {
        text(ctx, s, cx - width(s) / 2f, y, color, shadow);
    }

    public static int width(String s) {
        if (s == null || s.isEmpty()) return 0;
        return MinecraftClient.getInstance().textRenderer.getWidth(styled(s));
    }

    /** Trims a string to fit max width, adding an ellipsis. */
    public static String trim(String s, float max) {
        if (width(s) <= max) return s;
        String e = "\u2026";
        while (s.length() > 1 && width(s + e) > max) s = s.substring(0, s.length() - 1);
        return s + e;
    }

    public static int fontHeight() {
        return MinecraftClient.getInstance().textRenderer.fontHeight;
    }

    public static boolean hovered(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && mx <= x + w && my >= y && my <= y + h;
    }

    /** Software clipping instead of GL scissor: some phone renderers (VirGL) break on glScissor. */
    public static boolean compat() {
        var f = com.visuals.module.ModuleManager.renderFix;
        return com.visuals.modules.RenderFix.phoneRenderer || (f != null && f.isEnabled() && f.softClip.on());
    }

    public static void scissor(DrawContext ctx, float x, float y, float w, float h) {
        if (compat()) return;
        ctx.enableScissor((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(x + w), (int) Math.ceil(y + h));
    }

    public static void endScissor(DrawContext ctx) {
        if (compat()) return;
        ctx.disableScissor();
    }
}
