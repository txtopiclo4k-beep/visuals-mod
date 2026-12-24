package com.visuals.gui;

import com.visuals.module.ModuleManager;
import com.visuals.modules.ClickGui;
import com.visuals.setting.*;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import net.minecraft.client.gui.DrawContext;

/** UI component for one setting. All shapes are rounded and animated. */
public abstract class SettingComp {
    final Setting<?> setting;
    final ClickGuiScreen screen;
    float x, y, w;
    final Anim hover = new Anim(14f);

    SettingComp(Setting<?> setting, ClickGuiScreen screen) {
        this.setting = setting;
        this.screen = screen;
    }

    static SettingComp of(Setting<?> s, ClickGuiScreen screen) {
        if (s instanceof BoolSetting b) return new Toggle(b, screen);
        if (s instanceof NumberSetting n) return new Slider(n, screen);
        if (s instanceof ModeSetting m) return new Mode(m, screen);
        if (s instanceof ColorSetting c) return new ColorPick(c, screen);
        throw new IllegalArgumentException("Unknown setting " + s);
    }

    static ClickGui cfg() { return ModuleManager.clickGui; }

    abstract float height();

    void render(DrawContext ctx, float x, float y, float w, int mx, int my) {
        this.x = x; this.y = y; this.w = w;
        hover.target(Render2D.hovered(mx, my, x, y, w, height()) ? 1f : 0f);
        draw(ctx, mx, my, hover.get());
    }

    abstract void draw(DrawContext ctx, int mx, int my, float hv);

    abstract boolean mouseClicked(double mx, double my, int button);

    boolean isSlider() { return false; }
    void drag(double mx) {}
    void release() {}

    boolean inside(double mx, double my) { return Render2D.hovered(mx, my, x, y, w, height()); }

    // ------------------------------------------------------------------ toggle switch
    static final class Toggle extends SettingComp {
        final BoolSetting s;
        final Anim knob;

        Toggle(BoolSetting s, ClickGuiScreen screen) {
            super(s, screen);
            this.s = s;
            this.knob = new Anim(s.on() ? 1f : 0f, 14f);
        }

        @Override float height() { return 15; }

        @Override
        void draw(DrawContext ctx, int mx, int my, float hv) {
            float k = knob.target(s.on() ? 1f : 0f).get();
            Render2D.text(ctx, s.getName(), x, y + 4, ColorUtil.lerp(cfg().subText(), cfg().text(), Math.max(hv, k * 0.6f)), false);
            float sw = 18, sh = 9, sx = x + w - sw, sy = y + 3;
            int off = ColorUtil.lerp(cfg().buttonBg(), 0xFF55555F, 0.5f);
            Render2D.roundRect(ctx, sx, sy, sw, sh, sh / 2f, ColorUtil.lerp(off, cfg().accent.get(), k));
            float kr = sh / 2f - 1.2f;
            float kx = sx + sh / 2f + (sw - sh) * k;
            Render2D.circle(ctx, kx, sy + sh / 2f, kr + 0.4f * hv, 0xFFFFFFFF);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my) || button != 0) return false;
            s.toggle();
            return true;
        }
    }

    // ------------------------------------------------------------------ slider
    static final class Slider extends SettingComp {
        final NumberSetting s;
        final Anim fill;
        final Anim grab = new Anim(16f);
        boolean dragging;

        Slider(NumberSetting s, ClickGuiScreen screen) {
            super(s, screen);
            this.s = s;
            this.fill = new Anim(ratio(), 16f);
        }

        float ratio() { return (float) ((s.get() - s.min) / (s.max - s.min)); }

        @Override float height() { return 22; }

        @Override
        void draw(DrawContext ctx, int mx, int my, float hv) {
            Render2D.text(ctx, s.getName(), x, y + 2, ColorUtil.lerp(cfg().subText(), cfg().text(), hv), false);
            String v = s.display();
            Render2D.text(ctx, v, x + w - Render2D.width(v), y + 2, cfg().text(), false);
            float f = fill.target(ratio()).get();
            float g = grab.target(dragging ? 1f : 0f).get();
            float by = y + 14, bh = 3;
            Render2D.roundRect(ctx, x, by, w, bh, bh / 2f, ColorUtil.lerp(cfg().buttonBg(), 0xFF55555F, 0.4f));
            Render2D.roundRect(ctx, x, by, Math.max(bh, w * f), bh, bh / 2f, cfg().accent.get());
            float kr = 3f + 0.8f * Math.max(hv, g);
            Render2D.circle(ctx, x + w * f, by + bh / 2f, kr, 0xFFFFFFFF);
            Render2D.circle(ctx, x + w * f, by + bh / 2f, kr - 1.3f, cfg().accent.get());
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my) || button != 0) return false;
            dragging = true;
            drag(mx);
            return true;
        }

        @Override boolean isSlider() { return true; }

        @Override
        void drag(double mx) {
            if (!dragging) return;
            double r = Math.max(0, Math.min(1, (mx - x) / w));
            s.set(s.min + (s.max - s.min) * r);
        }

        @Override void release() { dragging = false; }
    }

    // ------------------------------------------------------------------ mode selector
    static final class Mode extends SettingComp {
        final ModeSetting s;
        final Anim chipW;
        final Anim flash = new Anim(10f);

        Mode(ModeSetting s, ClickGuiScreen screen) {
            super(s, screen);
            this.s = s;
            this.chipW = new Anim(Render2D.width(s.get()) + 10, 14f);
        }

        @Override float height() { return 16; }

        @Override
        void draw(DrawContext ctx, int mx, int my, float hv) {
            Render2D.text(ctx, s.getName(), x, y + 4, ColorUtil.lerp(cfg().subText(), cfg().text(), hv), false);
            float cw = chipW.target(Render2D.width(s.get()) + 10).get();
            float fl = flash.target(0f).get();
            float cx = x + w - cw;
            int bg = ColorUtil.lerp(ColorUtil.lerp(cfg().buttonBg(), 0xFF55555F, 0.35f), cfg().accent.get(), Math.max(0.25f * hv, fl));
            Render2D.roundRect(ctx, cx, y + 2, cw, 12, 6, bg);
            Render2D.textCentered(ctx, s.get(), cx + cw / 2f, y + 4, cfg().text(), false);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my)) return false;
            s.cycle(button == 1 ? -1 : 1);
            flash.set(1f);
            flash.target(0f);
            return true;
        }
    }

    // ------------------------------------------------------------------ colour picker
    static final class ColorPick extends SettingComp {
        final ColorSetting s;
        final Anim open = new Anim(0f, 12f);
        boolean expanded;
        int dragBar = -1; // 0 hue, 1 saturation, 2 brightness, 3 alpha

        ColorPick(ColorSetting s, ClickGuiScreen screen) {
            super(s, screen);
            this.s = s;
        }

        @Override float height() { return 15 + 52 * open.peek(); }

        @Override
        void draw(DrawContext ctx, int mx, int my, float hv) {
            float o = open.target(expanded ? 1f : 0f).get();
            Render2D.text(ctx, s.getName(), x, y + 4, ColorUtil.lerp(cfg().subText(), cfg().text(), hv), false);
            float pr = 4.5f + hv * 0.5f;
            Render2D.circle(ctx, x + w - 5, y + 7.5f, pr + 1, 0xFFFFFFFF);
            Render2D.circle(ctx, x + w - 5, y + 7.5f, pr, 0xFF000000 | (s.get() & 0xFFFFFF));
            if (o < 0.02f) return;

            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = old * o;
            float by = y + 16;
            // hue
            bar(ctx, by, 0, s.hue, mx);
            // saturation
            bar(ctx, by + 10, 1, s.sat, mx);
            // brightness
            bar(ctx, by + 20, 2, s.bri, mx);
            // alpha
            bar(ctx, by + 30, 3, s.alpha / 255f, mx);
            // rainbow toggle chip
            String rb = "Rainbow";
            float cw = Render2D.width(rb) + 10;
            Render2D.roundRect(ctx, x, by + 39, cw, 11, 5.5f,
                    s.rainbow ? cfg().accent.get() : ColorUtil.lerp(cfg().buttonBg(), 0xFF55555F, 0.35f));
            Render2D.text(ctx, rb, x + 5, by + 41, cfg().text(), false);
            Render2D.globalAlpha = old;
        }

        private void bar(DrawContext ctx, float by, int kind, float value, int mx) {
            float bh = 5;
            switch (kind) {
                case 0 -> {
                    int steps = 6;
                    for (int i = 0; i < steps; i++) {
                        float sx = x + w * i / steps, ex = w / steps;
                        Render2D.hGradient(ctx, sx, by, ex + 0.5f, bh,
                                ColorUtil.hsb(i / (float) steps, 1, 1, 255), ColorUtil.hsb((i + 1) / (float) steps, 1, 1, 255));
                    }
                }
                case 1 -> Render2D.hGradient(ctx, x, by, w, bh, ColorUtil.hsb(s.hue, 0, s.bri, 255), ColorUtil.hsb(s.hue, 1, s.bri, 255));
                case 2 -> Render2D.hGradient(ctx, x, by, w, bh, 0xFF000000, ColorUtil.hsb(s.hue, s.sat, 1, 255));
                default -> Render2D.hGradient(ctx, x, by, w, bh, 0x00FFFFFF & ColorUtil.hsb(s.hue, s.sat, s.bri, 0), ColorUtil.hsb(s.hue, s.sat, s.bri, 255));
            }
            float kx = x + w * value;
            Render2D.circle(ctx, kx, by + bh / 2f, 3.2f, 0xFFFFFFFF);
            Render2D.circle(ctx, kx, by + bh / 2f, 2f, 0xFF202028);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my)) return false;
            if (my < y + 15) {
                expanded = !expanded;
                return true;
            }
            if (!expanded) return false;
            float by = y + 16;
            for (int i = 0; i < 4; i++) {
                if (my >= by + i * 10 - 2 && my <= by + i * 10 + 7) {
                    dragBar = i;
                    drag(mx);
                    return true;
                }
            }
            if (my >= by + 39 && my <= by + 50 && mx <= x + Render2D.width("Rainbow") + 10) {
                s.rainbow = !s.rainbow;
                return true;
            }
            return true;
        }

        @Override boolean isSlider() { return dragBar >= 0; }

        @Override
        void drag(double mx) {
            if (dragBar < 0) return;
            float r = (float) Math.max(0, Math.min(1, (mx - x) / w));
            switch (dragBar) {
                case 0 -> s.hue = Math.min(0.999f, r);
                case 1 -> s.sat = r;
                case 2 -> s.bri = r;
                default -> s.alpha = Math.round(r * 255);
            }
        }

        @Override void release() { dragBar = -1; }
    }
}
