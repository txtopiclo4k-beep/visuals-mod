package com.visuals.gui;

import com.google.gson.JsonObject;
import com.visuals.VisualsClient;
import com.visuals.config.ConfigManager;
import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.modules.ClickGui;
import com.visuals.setting.*;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

/**
 * Click GUI: one rounded panel per category, animated opening/closing,
 * rounded module buttons with press + ripple animation and expandable settings.
 */
public class ClickGuiScreen extends Screen {
    // ------------------------------------------------------------------ layout constants
    static final float PANEL_W = 116;
    static final float HEADER_H = 22;
    static final float BUTTON_H = 17;
    static final float PAD = 4;

    // persistent panel state (position / collapsed) shared between openings
    private static final Map<Category, float[]> PANEL_STATE = new EnumMap<>(Category.class);

    private final List<Panel> panels = new ArrayList<>();
    private float scroll;
    private long openTime;
    private long closeTime = -1;
    private Panel dragging;
    private float dragOffX, dragOffY;
    private ModuleButton pressed;
    private SettingComp activeSlider;
    private Module hoveredModule;
    private final Anim descAnim = new Anim(10f);
    private String lastDesc = "";

    public ClickGuiScreen() {
        super(Text.literal("Visuals"));
        int i = 0;
        for (Category c : Category.values()) {
            float[] st = PANEL_STATE.computeIfAbsent(c, k -> new float[]{0, 0, 0, -1});
            if (st[3] < 0) { // not yet placed
                st[0] = 12 + i * (PANEL_W + 10);
                st[1] = 28;
                st[3] = 1;
            }
            panels.add(new Panel(c, i, st));
            i++;
        }
    }

    @Override
    protected void init() {
        openTime = System.currentTimeMillis();
        closeTime = -1;
        layoutDefault();
        // keep panels on screen if the window got smaller
        for (Panel p : panels) {
            p.state[0] = Math.max(0, Math.min(p.state[0], width - PANEL_W));
            p.state[1] = Math.max(0, Math.min(p.state[1], height - HEADER_H));
        }
    }

    /** Places panels that the user hasn't moved: centred, wrapping into rows when the screen is narrow. */
    private void layoutDefault() {
        boolean anyCustom = false;
        for (Panel p : panels) if (p.state[3] >= 2) anyCustom = true;
        if (anyCustom) return;
        List<Panel> ordered = new ArrayList<>(panels);
        ordered.sort(Comparator.comparingInt(p -> p.index));
        float gap = 8;
        int cols = Math.max(1, Math.min(panels.size(), (int) ((width - 12 + gap) / (PANEL_W + gap))));
        float rowY = 30 + scroll;
        for (int start = 0; start < ordered.size(); start += cols) {
            int end = Math.min(ordered.size(), start + cols);
            int n = end - start;
            float total = n * PANEL_W + (n - 1) * gap;
            float x = (width - total) / 2f;
            float rowH = 0;
            for (int i = start; i < end; i++) {
                Panel p = ordered.get(i);
                p.state[0] = x;
                p.state[1] = rowY;
                x += PANEL_W + gap;
                rowH = Math.max(rowH, p.baseHeight());
            }
            rowY += rowH + gap;
        }
    }

    private static ClickGui cfg() { return ModuleManager.clickGui; }

    private float duration() { return 320f / cfg().animSpeed.f(); }

    /** 0..1 progress for the whole screen (1 = fully open). */
    private float globalProgress() {
        long now = System.currentTimeMillis();
        if (closeTime >= 0) {
            float t = (now - closeTime) / (duration() * 0.7f);
            return Math.max(0f, 1f - t);
        }
        return Math.min(1f, (now - openTime) / duration());
    }

    private float panelProgress(Panel p) {
        long now = System.currentTimeMillis();
        if (closeTime >= 0) return globalProgress();
        float t = (now - openTime - p.index * 45f / cfg().animSpeed.f()) / duration();
        return Math.max(0f, Math.min(1f, t));
    }

    private boolean closing() { return closeTime >= 0; }

    private void startClose() {
        if (!closing()) {
            closeTime = System.currentTimeMillis();
            ConfigManager.save();
        }
    }

    @Override
    public void close() {
        startClose();
    }

    @Override
    public boolean shouldPause() { return false; }

    // ------------------------------------------------------------------ rendering
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        float p = Anim.easeOutCubic(globalProgress());
        int a = (int) (cfg().dim.get() * p);
        if (a > 0) ctx.fill(0, 0, width, height, a << 24);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Anim.speedMul = cfg().animSpeed.f();
        if (closing() && globalProgress() <= 0f) {
            Render2D.globalAlpha = 1f;
            if (client != null) client.setScreen(null);
            return;
        }
        if (activeSlider != null) activeSlider.drag(mouseX);
        if (dragging != null) {
            dragging.state[0] = Math.max(0, Math.min(width - PANEL_W, mouseX - dragOffX));
            dragging.state[1] = Math.max(0, Math.min(height - HEADER_H, mouseY - dragOffY));
        }

        hoveredModule = null;
        layoutDefault();
        // draw the dragged panel last so it's on top
        List<Panel> order = new ArrayList<>(panels);
        if (dragging != null) { order.remove(dragging); order.add(dragging); }
        for (Panel p : order) {
            float t = panelProgress(p);
            if (t <= 0f) continue;
            renderPanelAnimated(ctx, p, t, mouseX, mouseY);
        }
        Render2D.globalAlpha = 1f;
        renderFooter(ctx);
    }

    private void renderPanelAnimated(DrawContext ctx, Panel p, float t, int mx, int my) {
        String mode = cfg().openAnim.get();
        float alpha = Anim.easeOutCubic(t);
        float cx = p.x() + PANEL_W / 2f, cy = p.y() + p.height() / 2f;
        ctx.getMatrices().pushMatrix();
        switch (mode) {
            case "Slide" -> ctx.getMatrices().translate(0, (1f - Anim.easeOutBack(t)) * -40f);
            case "Fade" -> {}
            default -> {
                float s = 0.75f + 0.25f * Anim.easeOutBack(t);
                ctx.getMatrices().translate(cx, cy);
                ctx.getMatrices().scale(s, s);
                ctx.getMatrices().translate(-cx, -cy);
            }
        }
        Render2D.globalAlpha = alpha;
        p.render(ctx, mx, my);
        ctx.getMatrices().popMatrix();
    }

    private void renderFooter(DrawContext ctx) {
        float gp = Anim.easeOutCubic(globalProgress());
        String desc = hoveredModule != null && cfg().descriptions.on() ? hoveredModule.getDescription() : null;
        if (desc != null) lastDesc = desc;
        float d = descAnim.target(desc != null ? 1f : 0f).get();
        String hint = "ЛКМ - вкл/выкл  •  ПКМ - настройки  •  Right Shift - закрыть";
        // one rounded pill at the top centre: shows the hint, cross-fades to the module description on hover
        float wHint = Render2D.width(hint) + 20;
        float wDesc = lastDesc.isEmpty() ? wHint : Render2D.width(lastDesc) + 24;
        float w = wHint + (wDesc - wHint) * d;
        float x = (width - w) / 2f, y = height - 64 + (1 - gp) * 10;
        Render2D.globalAlpha = gp;
        Render2D.roundRect(ctx, x - 1, y - 1, w + 2, 20, 10, 0x40000000);
        Render2D.roundRect(ctx, x, y, w, 18, 9, cfg().panelBg());
        Render2D.scissor(ctx, x, y, w, 18);
        if (d < 0.99f) {
            Render2D.globalAlpha = gp * (1 - d);
            Render2D.text(ctx, hint, (width - Render2D.width(hint)) / 2f, y + 5, cfg().subText(), false);
        }
        if (d > 0.01f && !lastDesc.isEmpty()) {
            Render2D.globalAlpha = gp * d;
            float tx = (width - Render2D.width(lastDesc)) / 2f + 4;
            Render2D.roundRect(ctx, tx - 8, y + 7.5f, 3, 3, 1.5f, cfg().accent.get());
            Render2D.text(ctx, lastDesc, tx, y + 5, cfg().text(), false);
        }
        ctx.disableScissor();
        Render2D.globalAlpha = 1f;
    }

    // ------------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (closing()) return false;
        // topmost first
        for (int i = panels.size() - 1; i >= 0; i--) {
            Panel p = panels.get(i);
            if (p.mouseClicked(mx, my, button)) {
                // bring panel to front
                panels.remove(p);
                panels.add(p);
                return true;
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        if (activeSlider != null) { activeSlider.release(); activeSlider = null; }
        if (pressed != null) {
            ModuleButton b = pressed;
            pressed = null;
            b.press.target(0f);
            if (button == 0 && b.hovered(mx, my) && b.module.isToggleable()) b.module.toggle();
            if (button == 0 && !b.module.isToggleable()) b.toggleExpand();
            return true;
        }
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double h, double v) {
        boolean custom = false;
        for (Panel p : panels) if (p.state[3] >= 2) custom = true;
        if (custom) for (Panel p : panels) p.state[1] += (float) v * 14f;
        else scroll = Math.min(0, scroll + (float) v * 14f);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int menu = KeyBindingHelper.getBoundKeyOf(VisualsClient.menuKey).getCode();
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == menu) {
            startClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    // ------------------------------------------------------------------ persistence
    public static JsonObject savePanels() {
        JsonObject o = new JsonObject();
        for (Map.Entry<Category, float[]> e : PANEL_STATE.entrySet()) {
            JsonObject p = new JsonObject();
            p.addProperty("x", e.getValue()[0]);
            p.addProperty("y", e.getValue()[1]);
            p.addProperty("collapsed", e.getValue()[2] > 0);
            p.addProperty("custom", e.getValue()[3] >= 2);
            o.add(e.getKey().name(), p);
        }
        return o;
    }

    public static void loadPanels(JsonObject o) {
        for (Category c : Category.values()) {
            if (!o.has(c.name())) continue;
            JsonObject p = o.getAsJsonObject(c.name());
            PANEL_STATE.put(c, new float[]{p.get("x").getAsFloat(), p.get("y").getAsFloat(),
                    p.has("collapsed") && p.get("collapsed").getAsBoolean() ? 1 : 0,
                    p.has("custom") && p.get("custom").getAsBoolean() ? 2 : 1});
        }
    }

    // ================================================================== Panel
    final class Panel {
        final Category category;
        final int index;
        final float[] state; // x, y, collapsed, placed
        final List<ModuleButton> buttons = new ArrayList<>();
        final Anim collapse;
        final Anim headerHover = new Anim(12f);

        Panel(Category category, int index, float[] state) {
            this.category = category;
            this.index = index;
            this.state = state;
            this.collapse = new Anim(state[2] > 0 ? 0f : 1f, 12f);
            for (Module m : ModuleManager.of(category)) buttons.add(new ModuleButton(m));
        }

        float x() { return state[0]; }
        float y() { return state[1]; }

        float contentHeight() {
            float h = PAD;
            for (ModuleButton b : buttons) h += b.height() + PAD;
            return h;
        }

        float height() { return HEADER_H + contentHeight() * collapse.peek(); }

        /** Height with all settings folded, used for the auto layout so panels don't jump around. */
        float baseHeight() { return HEADER_H + PAD + buttons.size() * (BUTTON_H + PAD); }

        void render(DrawContext ctx, int mx, int my) {
            float open = collapse.target(state[2] > 0 ? 0f : 1f).get();
            float r = cfg().radius.f() + 2;
            float x = x(), y = y();
            float h = HEADER_H + contentHeight() * open;
            int accent = cfg().accent.get();

            // shadow + body
            Render2D.roundRect(ctx, x - 1.5f, y - 1.5f, PANEL_W + 3, h + 3, r + 1.5f, 0x40000000);
            Render2D.roundRect(ctx, x, y, PANEL_W, h, r, cfg().panelBg());

            // header
            boolean hh = Render2D.hovered(mx, my, x, y, PANEL_W, HEADER_H);
            float hv = headerHover.target(hh ? 1f : 0f).get();
            Render2D.roundRect(ctx, x + 3, y + 3, PANEL_W - 6, HEADER_H - 6, r - 1,
                    ColorUtil.lerp(Render2D.withAlpha(accent, 0.18f), Render2D.withAlpha(accent, 0.30f), hv));
            Render2D.text(ctx, category.icon, x + 9, y + 7, accent, false);
            Render2D.text(ctx, category.title, x + 21, y + 7, cfg().text(), false);
            String arrow = open > 0.5f ? "-" : "+";
            Render2D.text(ctx, arrow, x + PANEL_W - 13, y + 7, cfg().subText(), false);

            if (open <= 0.01f) return;
            Render2D.scissor(ctx, x, y + HEADER_H - 1, PANEL_W, h - HEADER_H + 1);
            float by = y + HEADER_H + PAD;
            for (ModuleButton b : buttons) {
                b.render(ctx, x + PAD, by, PANEL_W - PAD * 2, mx, my);
                by += b.height() + PAD;
            }
            ctx.disableScissor();
        }

        boolean mouseClicked(double mx, double my, int button) {
            float x = x(), y = y();
            if (Render2D.hovered(mx, my, x, y, PANEL_W, HEADER_H)) {
                if (button == 0) {
                    dragging = this;
                    state[3] = 2; // user placed
                    dragOffX = (float) mx - x;
                    dragOffY = (float) my - y;
                } else if (button == 1) {
                    state[2] = state[2] > 0 ? 0 : 1;
                }
                return true;
            }
            if (collapse.peek() < 0.5f) return false;
            if (!Render2D.hovered(mx, my, x, y, PANEL_W, height())) return false;
            for (ModuleButton b : buttons) if (b.mouseClicked(mx, my, button)) return true;
            return true; // swallow clicks on the panel body
        }
    }

    // ================================================================== Module button
    final class ModuleButton {
        final Module module;
        final Anim toggle;
        final Anim hover = new Anim(14f);
        final Anim press = new Anim(18f);
        final Anim expand = new Anim(0f, 11f);
        final List<Ripple> ripples = new ArrayList<>();
        final List<SettingComp> comps = new ArrayList<>();
        boolean expanded;
        float bx, by, bw;

        ModuleButton(Module module) {
            this.module = module;
            this.toggle = new Anim(module.isEnabled() ? 1f : 0f, 10f);
            for (Setting<?> s : module.getSettings()) comps.add(SettingComp.of(s, ClickGuiScreen.this));
        }

        float settingsHeight() {
            float h = 0;
            for (SettingComp c : comps) if (c.setting.isVisible()) h += c.height();
            return h + (h > 0 ? 4 : 0);
        }

        float height() { return BUTTON_H + settingsHeight() * expand.peek(); }

        void toggleExpand() {
            if (comps.isEmpty()) return;
            expanded = !expanded;
        }

        boolean hovered(double mx, double my) {
            return Render2D.hovered(mx, my, bx, by, bw, BUTTON_H);
        }

        void render(DrawContext ctx, float x, float y, float w, int mx, int my) {
            bx = x; by = y; bw = w;
            ClickGui g = cfg();
            int accent = g.accent.get();
            float r = g.radius.f();
            boolean hov = hovered(mx, my);
            if (hov) hoveredModule = module;
            float tv = toggle.target(module.isEnabled() ? 1f : 0f).get();
            float hv = hover.target(hov ? 1f : 0f).get();
            float pv = press.get();
            float ev = expand.target(expanded ? 1f : 0f).get();

            if (ev > 0.01f) {
                float sh0 = settingsHeight() * ev;
                Render2D.roundRect(ctx, x + 1, y + BUTTON_H - r - 1, w - 2, sh0 + r + 1, r, ColorUtil.darker(g.buttonBg(), 0.75f));
            }

            // press animation: shrink a little around the centre
            float s = 1f - 0.06f * pv;
            float cx = x + w / 2f, cy = y + BUTTON_H / 2f;
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(cx, cy);
            ctx.getMatrices().scale(s, s);
            ctx.getMatrices().translate(-cx, -cy);

            int base = ColorUtil.lerp(g.buttonBg(), ColorUtil.lerp(g.buttonBg(), 0xFFFFFFFF, 0.06f), hv);
            int on = ColorUtil.lerp(accent, ColorUtil.lerp(accent, 0xFFFFFFFF, 0.15f), hv);
            Render2D.roundRect(ctx, x, y, w, BUTTON_H, r, ColorUtil.lerp(base, on, tv));

            // ripples (clamped to the button rectangle)
            if (g.ripple.on()) {
                Iterator<Ripple> it = ripples.iterator();
                while (it.hasNext()) {
                    Ripple rp = it.next();
                    float t = (System.currentTimeMillis() - rp.start) / (450f / g.animSpeed.f());
                    if (t >= 1f) { it.remove(); continue; }
                    float e = Anim.easeOutCubic(t);
                    float rad = e * (w + 10);
                    float rx1 = Math.max(x, rp.x - rad), rx2 = Math.min(x + w, rp.x + rad);
                    float ry1 = Math.max(y, rp.y - rad), ry2 = Math.min(y + BUTTON_H, rp.y + rad);
                    int rc = Render2D.withAlpha(0xFFFFFFFF, 0.35f * (1f - t));
                    Render2D.roundRect(ctx, rx1, ry1, rx2 - rx1, ry2 - ry1, Math.min(r, rad), rc);
                }
            }

            int txt = ColorUtil.lerp(g.text(), 0xFFFFFFFF, tv);
            Render2D.text(ctx, module.getName(), x + 6, y + (BUTTON_H - 8) / 2f + 0.5f, txt, false);

            if (!comps.isEmpty()) {
                // three dots that rotate into a line when expanded
                float dx = x + w - 10, dy = y + BUTTON_H / 2f;
                int dc = Render2D.withAlpha(txt, 0.8f);
                for (int i = -1; i <= 1; i++) {
                    float ox = i * 2.6f * ev, oy = i * 2.6f * (1 - ev);
                    Render2D.circle(ctx, dx + ox, dy + oy, 0.9f, dc);
                }
            }
            ctx.getMatrices().popMatrix();

            // settings
            if (ev > 0.01f) {
                float sh = settingsHeight() * ev;
                float sy = y + BUTTON_H + 2;
                ctx.getMatrices().pushMatrix();
                Render2D.scissor(ctx, x, y + BUTTON_H, w, sh);
                float old = Render2D.globalAlpha;
                Render2D.globalAlpha = old * ev;
                for (SettingComp c : comps) {
                    if (!c.setting.isVisible()) continue;
                    c.render(ctx, x + 5, sy, w - 10, mx, my);
                    sy += c.height();
                }
                Render2D.globalAlpha = old;
                ctx.disableScissor();
                ctx.getMatrices().popMatrix();
                // restore the panel scissor area
            }
            // re-enable panel scissor isn't needed: Minecraft keeps a scissor stack
        }

        boolean mouseClicked(double mx, double my, int button) {
            if (hovered(mx, my)) {
                if (button == 0) {
                    pressed = this;
                    press.target(1f);
                    ripples.add(new Ripple((float) mx, (float) my));
                } else if (button == 1) {
                    toggleExpand();
                    ripples.add(new Ripple((float) mx, (float) my));
                }
                return true;
            }
            if (expand.peek() > 0.5f) {
                for (SettingComp c : comps) {
                    if (!c.setting.isVisible()) continue;
                    if (c.mouseClicked(mx, my, button)) {
                        if (c.isSlider()) activeSlider = c;
                        return true;
                    }
                }
            }
            return false;
        }
    }

    record Ripple(float x, float y, long start) {
        Ripple(float x, float y) { this(x, y, System.currentTimeMillis()); }
    }
}
