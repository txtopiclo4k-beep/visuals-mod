package com.visuals.gui;

import com.visuals.setting.*;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;

/** UI control for one setting, drawn with theme tokens. */
public abstract class SettingComp {
    final Setting<?> setting;
    float x, y, w;
    final Anim hover = new Anim(16f);

    SettingComp(Setting<?> setting) {
        this.setting = setting;
    }

    static SettingComp of(Setting<?> s) {
        if (s instanceof BoolSetting b) return new Toggle(b);
        if (s instanceof NumberSetting n) return new Slider(n);
        if (s instanceof ModeSetting m) return new Mode(m);
        if (s instanceof ColorSetting c) return new ColorPick(c);
        throw new IllegalArgumentException("Unknown setting " + s);
    }

    abstract float height();

    void render(DrawContext ctx, float x, float y, float w, double mx, double my) {
        this.x = x; this.y = y; this.w = w;
        hover.target(Render2D.hovered(mx, my, x, y, w, height()) ? 1f : 0f);
        draw(ctx, mx, my, hover.get());
    }

    abstract void draw(DrawContext ctx, double mx, double my, float hv);

    abstract boolean mouseClicked(double mx, double my, int button);

    boolean isDragging() { return false; }
    void drag(double mx) {}
    void release() {}

    boolean inside(double mx, double my) { return Render2D.hovered(mx, my, x, y, w, height()); }

    int label(float hv) { return ColorUtil.lerp(Theme.text2(), Theme.text(), hv); }

    // ------------------------------------------------------------------ switch
    static final class Toggle extends SettingComp {
        final BoolSetting s;
        final Anim knob;

        Toggle(BoolSetting s) {
            super(s);
            this.s = s;
            this.knob = new Anim(s.on() ? 1f : 0f, 18f);
        }

        @Override float height() { return 18; }

        @Override
        void draw(DrawContext ctx, double mx, double my, float hv) {
            float k = knob.target(s.on() ? 1f : 0f).get();
            Render2D.text(ctx, Render2D.trim(s.getName(), w - 28), x, y + 5, label(hv), false);
            Widgets.toggle(ctx, x + w - 20, y + 3.5f, k, hv);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my) || button != 0) return false;
            s.toggle();
            Widgets.click();
            return true;
        }
    }

    // ------------------------------------------------------------------ slider
    static final class Slider extends SettingComp {
        final NumberSetting s;
        final Anim fill;
        final Anim grab = new Anim(18f);
        boolean dragging;

        Slider(NumberSetting s) {
            super(s);
            this.s = s;
            this.fill = new Anim(ratio(), 18f);
        }

        float ratio() { return (float) ((s.get() - s.min) / (s.max - s.min)); }

        @Override float height() { return 25; }

        @Override
        void draw(DrawContext ctx, double mx, double my, float hv) {
            String v = s.display();
            Render2D.text(ctx, Render2D.trim(s.getName(), w - Render2D.width(v) - 8), x, y + 3, label(hv), false);
            Render2D.text(ctx, v, x + w - Render2D.width(v), y + 3, Theme.text(), false);
            float f = fill.target(ratio()).get();
            float g = grab.target(dragging ? 1f : 0f).get();
            float by = y + 16, bh = 3;
            Render2D.roundRect(ctx, x, by, w, bh, bh / 2f, Theme.raised());
            Render2D.roundRect(ctx, x, by, Math.max(bh, w * f), bh, bh / 2f, Theme.accent());
            float kr = 3.5f + 0.7f * Math.max(hv, g);
            Render2D.circle(ctx, x + w * f, by + bh / 2f, kr, Theme.light() ? 0xFFFFFFFF : 0xFFEDEDED);
            Render2D.circle(ctx, x + w * f, by + bh / 2f, kr - 1.5f, Theme.accent());
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my) || button != 0) return false;
            dragging = true;
            drag(mx);
            return true;
        }

        @Override boolean isDragging() { return dragging; }

        @Override
        void drag(double mx) {
            if (!dragging) return;
            double r = Math.max(0, Math.min(1, (mx - x) / w));
            s.set(s.min + (s.max - s.min) * r);
        }

        @Override void release() { dragging = false; }
    }

    // ------------------------------------------------------------------ mode (segmented chip with arrows)
    static final class Mode extends SettingComp {
        final ModeSetting s;
        final Anim chipW;
        final Anim flash = new Anim(12f);

        Mode(ModeSetting s) {
            super(s);
            this.s = s;
            this.chipW = new Anim(Render2D.width(s.get()) + 22, 16f);
        }

        @Override float height() { return 19; }

        @Override
        void draw(DrawContext ctx, double mx, double my, float hv) {
            float cw = chipW.target(Render2D.width(s.get()) + 22).get();
            float fl = flash.target(0f).get();
            float cx = x + w - cw;
            Render2D.text(ctx, Render2D.trim(s.getName(), w - cw - 6), x, y + 5, label(hv), false);
            Render2D.roundRect(ctx, cx, y + 2, cw, 14, 5, ColorUtil.lerp(Theme.raised(), Theme.accent(), fl * 0.5f));
            Render2D.text(ctx, "\u2039", cx + 4, y + 5, Theme.text3(), false);
            Render2D.text(ctx, "\u203A", cx + cw - 4 - Render2D.width("\u203A"), y + 5, Theme.text3(), false);
            Render2D.textCentered(ctx, s.get(), cx + cw / 2f, y + 5, Theme.text(), false);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my)) return false;
            float cw = chipW.peek();
            boolean left = button == 1 || (mx < x + w - cw / 2f && mx >= x + w - cw);
            s.cycle(left ? -1 : 1);
            flash.set(1f);
            flash.target(0f);
            Widgets.click();
            return true;
        }
    }

    // ------------------------------------------------------------------ colour
    static final class ColorPick extends SettingComp {
        final ColorSetting s;
        final Anim open = new Anim(0f, 14f);
        boolean expanded;
        int dragBar = -1;

        ColorPick(ColorSetting s) {
            super(s);
            this.s = s;
        }

        @Override float height() { return 18 + 56 * open.peek(); }

        @Override
        void draw(DrawContext ctx, double mx, double my, float hv) {
            float o = open.target(expanded ? 1f : 0f).get();
            Render2D.text(ctx, Render2D.trim(s.getName(), w - 40), x, y + 5, label(hv), false);
            String hex = String.format("#%06X", s.get() & 0xFFFFFF);
            float sw = 22;
            Render2D.text(ctx, hex, x + w - sw - 4 - Render2D.width(hex), y + 5, Theme.text3(), false);
            Render2D.roundRect(ctx, x + w - sw, y + 3, sw, 12, 4, Theme.line());
            Render2D.roundRect(ctx, x + w - sw + 1, y + 4, sw - 2, 10, 3, 0xFF000000 | (s.get() & 0xFFFFFF));
            if (o < 0.02f) return;

            float old = Render2D.globalAlpha;
            Render2D.globalAlpha = old * o;
            float by = y + 21;
            bar(ctx, by, 0, s.hue);
            bar(ctx, by + 10, 1, s.sat);
            bar(ctx, by + 20, 2, s.bri);
            bar(ctx, by + 30, 3, s.alpha / 255f);
            String rb = "Радуга";
            float cw = Render2D.width(rb) + 12;
            Render2D.roundRect(ctx, x, by + 39, cw, 13, 4.5f, s.rainbow ? Theme.accent() : Theme.raised());
            Render2D.text(ctx, rb, x + 6, by + 42, s.rainbow ? Theme.onAccent() : Theme.text2(), false);
            Render2D.globalAlpha = old;
        }

        private void bar(DrawContext ctx, float by, int kind, float value) {
            float bh = 5;
            switch (kind) {
                case 0 -> {
                    int steps = 6;
                    for (int i = 0; i < steps; i++) {
                        Render2D.hGradient(ctx, x + w * i / steps, by, w / steps + 0.5f, bh,
                                ColorUtil.hsb(i / (float) steps, 1, 1, 255), ColorUtil.hsb((i + 1) / (float) steps, 1, 1, 255));
                    }
                }
                case 1 -> Render2D.hGradient(ctx, x, by, w, bh, ColorUtil.hsb(s.hue, 0, s.bri, 255), ColorUtil.hsb(s.hue, 1, s.bri, 255));
                case 2 -> Render2D.hGradient(ctx, x, by, w, bh, 0xFF000000, ColorUtil.hsb(s.hue, s.sat, 1, 255));
                default -> Render2D.hGradient(ctx, x, by, w, bh, Theme.raised(), ColorUtil.hsb(s.hue, s.sat, s.bri, 255));
            }
            float kx = x + w * value;
            Render2D.circle(ctx, kx, by + bh / 2f, 3.4f, 0xFFFFFFFF);
            Render2D.circle(ctx, kx, by + bh / 2f, 2.1f, 0xFF19191B);
        }

        @Override
        boolean mouseClicked(double mx, double my, int button) {
            if (!inside(mx, my)) return false;
            if (my < y + 18) {
                expanded = !expanded;
                Widgets.click();
                return true;
            }
            if (!expanded) return false;
            float by = y + 21;
            for (int i = 0; i < 4; i++) {
                if (my >= by + i * 10 - 2 && my <= by + i * 10 + 7) {
                    dragBar = i;
                    drag(mx);
                    return true;
                }
            }
            if (my >= by + 39 && my <= by + 52 && mx <= x + Render2D.width("Радуга") + 12) {
                s.rainbow = !s.rainbow;
                Widgets.click();
            }
            return true;
        }

        @Override boolean isDragging() { return dragBar >= 0; }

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
