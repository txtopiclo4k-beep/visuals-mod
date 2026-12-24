package com.visuals.gui;

import com.google.gson.JsonObject;
import com.visuals.VisualsClient;
import com.visuals.config.ConfigManager;
import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.setting.Setting;
import com.visuals.util.Anim;
import com.visuals.util.ColorUtil;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.*;

/**
 * Single-window menu: sidebar with sections, searchable module list and a settings pane
 * that slides in from the right. Everything is rounded, scaled by the "Масштаб меню" setting.
 */
public class ClickGuiScreen extends Screen {
    static final float W = 470, H = 292, SIDE = 120, PANE_W = 206;
    static final float ROW_H = 32, ROW_GAP = 4;

    // remembered between openings
    private static Category section = Category.RENDER;
    private static float offX, offY;

    private final String version = FabricLoader.getInstance().getModContainer(VisualsClient.MOD_ID)
            .map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse("");

    private long openTime, closeTime = -1;
    private String search = "";
    private boolean searchFocused;
    private float scroll;
    private final Anim scrollAnim = new Anim(0f, 18f);
    private float paneScroll;
    private final Anim paneScrollAnim = new Anim(0f, 18f);

    private final Map<Module, Row> rows = new HashMap<>();
    private final Map<Category, Anim> sideHover = new EnumMap<>(Category.class);
    private final Anim sectionMarker = new Anim(0f, 16f);
    private final Anim hudBtnHover = new Anim(16f), uiBtnHover = new Anim(16f), searchHover = new Anim(16f);

    private Module pane;
    private final Anim paneAnim = new Anim(0f, 14f);
    private final List<SettingComp> paneComps = new ArrayList<>();
    private Module paneShown; // stays set during close animation
    private boolean bindListening;
    private final Anim bindHover = new Anim(16f);
    private final Anim paneToggle = new Anim(0f, 18f);

    private Row pressedRow;
    private SettingComp dragging;
    private boolean draggingWindow;
    private double dragStartX, dragStartY;
    private float dragOffX, dragOffY;

    public ClickGuiScreen() {
        super(Text.literal("Visuals"));
    }

    static final class Row {
        final Module m;
        final Anim hover = new Anim(16f), press = new Anim(20f), on, appear = new Anim(0f, 14f), chev = new Anim(16f);
        float y;

        Row(Module m) {
            this.m = m;
            this.on = new Anim(m.isEnabled() ? 1f : 0f, 18f);
        }
    }

    @Override
    protected void init() {
        if (closeTime < 0) openTime = System.currentTimeMillis();
        clampWindow();
    }

    // ------------------------------------------------------------------ geometry
    private float scale() {
        return ModuleManager.clickGui.scale.f();
    }

    private float cx() { return width / 2f + offX; }
    private float cy() { return height / 2f + offY; }
    private float x0() { return cx() - W / 2f; }
    private float y0() { return cy() - H / 2f; }

    /** Converts screen mouse coordinates into the unscaled window space. */
    private double lx(double mx) { return (mx - cx()) / scale() + cx(); }
    private double ly(double my) { return (my - cy()) / scale() + cy(); }

    private void clampWindow() {
        float s = scale();
        float maxX = Math.max(0, (width - W * s) / 2f), maxY = Math.max(0, (height - H * s) / 2f);
        offX = Math.max(-maxX, Math.min(maxX, offX));
        offY = Math.max(-maxY, Math.min(maxY, offY));
    }

    private float openProgress() {
        long now = System.currentTimeMillis();
        float spd = Math.max(0.3f, ModuleManager.clickGui.animSpeed.f());
        if (closeTime >= 0) {
            float t = (now - closeTime) / (150f / spd);
            return 1f - Anim.easeOutCubic(Math.min(1f, t));
        }
        return Anim.easeOutCubic(Math.min(1f, (now - openTime) / (230f / spd)));
    }

    // ------------------------------------------------------------------ data
    private List<Module> visibleModules() {
        List<Module> out = new ArrayList<>();
        String q = search.trim().toLowerCase(Locale.ROOT);
        for (Module m : ModuleManager.all()) {
            if (m == ModuleManager.clickGui) continue;
            if (q.isEmpty()) {
                if (m.getCategory() == section) out.add(m);
            } else if (m.getName().toLowerCase(Locale.ROOT).contains(q)
                    || m.getDescription().toLowerCase(Locale.ROOT).contains(q)) {
                out.add(m);
            }
        }
        return out;
    }

    private int count(Category c) {
        int n = 0;
        for (Module m : ModuleManager.of(c)) if (m != ModuleManager.clickGui) n++;
        return n;
    }

    private int enabledCount(Category c) {
        int n = 0;
        for (Module m : ModuleManager.of(c)) if (m != ModuleManager.clickGui && m.isEnabled()) n++;
        return n;
    }

    private void openPane(Module m) {
        pane = m;
        paneShown = m;
        bindListening = false;
        paneComps.clear();
        for (Setting<?> s : m.getSettings()) paneComps.add(SettingComp.of(s));
        paneScroll = 0;
        paneScrollAnim.set(0);
        paneToggle.set(m.isEnabled() ? 1f : 0f);
        paneAnim.target(1f);
    }

    private void closePane() {
        pane = null;
        bindListening = false;
        paneAnim.target(0f);
    }

    // ------------------------------------------------------------------ rendering
    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // no vanilla blur: we draw our own dim layer
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        Anim.speedMul = ModuleManager.clickGui.animSpeed.f();
        float p = openProgress();
        if (closeTime >= 0 && p <= 0.001f) {
            Render2D.globalAlpha = 1f;
            if (client != null) client.setScreen(null);
            return;
        }
        int dim = ModuleManager.clickGui.dim.i();
        ctx.fill(0, 0, width, height, ColorUtil.argb(Math.round(dim * p), 8, 8, 9));

        float s = scale() * (0.97f + 0.03f * p);
        float rise = (1f - p) * 8f;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(cx(), cy() + rise);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-cx(), -cy());
        Render2D.globalAlpha = p;
        Render2D.useCustomFont = true;

        double mx = (mouseX - cx()) / s + cx(), my = (mouseY - cy() - rise) / s + cy();
        float x0 = x0(), y0 = y0();
        float rw = 14;

        // soft shadow, then window with hairline
        Render2D.roundRect(ctx, x0 - 3, y0 - 1, W + 6, H + 7, rw + 3, 0x22000000);
        Render2D.roundRect(ctx, x0 - 1, y0, W + 2, H + 3, rw + 1, 0x30000000);
        Render2D.roundRectOutline(ctx, x0, y0, W, H, rw, 1, Theme.line(), Theme.bg());

        drawSidebar(ctx, x0, y0, mx, my);
        drawContent(ctx, x0 + SIDE, y0, mx, my);
        drawPane(ctx, x0, y0, mx, my);

        Render2D.globalAlpha = 1f;
        ctx.getMatrices().popMatrix();
    }

    private void drawSidebar(DrawContext ctx, float x0, float y0, double mx, double my) {
        // sidebar surface (left part of the window), separated by a hairline
        Render2D.roundRect(ctx, x0 + 1, y0 + 1, SIDE - 1, H - 2, 13, Theme.card());
        Render2D.rect(ctx, x0 + SIDE - 12, y0 + 1, 12, H - 2, Theme.card());
        Render2D.rect(ctx, x0 + SIDE, y0 + 1, 1, H - 2, Theme.line());

        // wordmark
        Render2D.text(ctx, "Visuals", x0 + 14, y0 + 14, Theme.text(), false, 1.35f);
        Render2D.text(ctx, version, x0 + 14 + Render2D.width("Visuals") * 1.35f + 4, y0 + 17, Theme.text3(), false);

        Render2D.text(ctx, "Разделы", x0 + 14, y0 + 38, Theme.text3(), false);
        float y = y0 + 50;
        int idx = 0, sel = 0;
        for (Category c : Category.values()) {
            if (c == section) sel = idx;
            idx++;
        }
        float marker = sectionMarker.target(sel).get();
        boolean searching = !search.isBlank();
        if (!searching) {
            float my0 = y + marker * 22;
            Render2D.roundRect(ctx, x0 + 8, my0, SIDE - 16, 19, 6, Theme.raised());
            Render2D.roundRect(ctx, x0 + 8, my0 + 5, 2, 9, 1, Theme.accent());
        }
        for (Category c : Category.values()) {
            boolean hov = Render2D.hovered(mx, my, x0 + 8, y, SIDE - 16, 19);
            float h = sideHover.computeIfAbsent(c, k -> new Anim(16f)).target(hov ? 1f : 0f).get();
            boolean active = c == section && !searching;
            if (!active && h > 0.01f) Render2D.roundRect(ctx, x0 + 8, y, SIDE - 16, 19, 6, Render2D.withAlpha(Theme.raised(), h * 0.6f));
            Render2D.text(ctx, c.title, x0 + 17, y + 6, active ? Theme.text() : ColorUtil.lerp(Theme.text2(), Theme.text(), h), false);
            String n = enabledCount(c) + "/" + count(c);
            Render2D.text(ctx, n, x0 + SIDE - 15 - Render2D.width(n), y + 6, Theme.text3(), false);
            y += 22;
        }

        // bottom actions
        float by = y0 + H - 74;
        Render2D.rect(ctx, x0 + 12, by - 6, SIDE - 24, 1, Theme.line());
        boolean hh = Render2D.hovered(mx, my, x0 + 8, by, SIDE - 16, 19);
        float h1 = hudBtnHover.target(hh ? 1f : 0f).get();
        if (h1 > 0.01f) Render2D.roundRect(ctx, x0 + 8, by, SIDE - 16, 19, 6, Render2D.withAlpha(Theme.raised(), h1 * 0.6f));
        Render2D.text(ctx, "Редактор HUD", x0 + 17, by + 6, ColorUtil.lerp(Theme.text2(), Theme.text(), h1), false);
        boolean uh = Render2D.hovered(mx, my, x0 + 8, by + 22, SIDE - 16, 19);
        float h2 = uiBtnHover.target(uh ? 1f : 0f).get();
        boolean uiActive = paneShown == ModuleManager.clickGui && pane != null;
        if (uiActive) Render2D.roundRect(ctx, x0 + 8, by + 22, SIDE - 16, 19, 6, Theme.raised());
        else if (h2 > 0.01f) Render2D.roundRect(ctx, x0 + 8, by + 22, SIDE - 16, 19, 6, Render2D.withAlpha(Theme.raised(), h2 * 0.6f));
        Render2D.text(ctx, "Интерфейс", x0 + 17, by + 28, uiActive ? Theme.text() : ColorUtil.lerp(Theme.text2(), Theme.text(), h2), false);

        // keycap hint
        String key = Widgets.keyName(KeyBindingHelper.getBoundKeyOf(VisualsClient.menuKey).getCode());
        float kw = Widgets.keycap(ctx, key, x0 + 14, y0 + H - 23, false);
        Render2D.text(ctx, "меню", x0 + 14 + kw + 5, y0 + H - 20, Theme.text3(), false);
    }

    private void drawContent(DrawContext ctx, float cx0, float y0, double mx, double my) {
        float cw = W - SIDE;
        boolean searching = !search.isBlank();
        String title = searching ? "Поиск" : section.title;
        Render2D.text(ctx, title, cx0 + 16, y0 + 14, Theme.text(), false, 1.35f);

        // search field
        float sw = 136, sh = 19, sx = cx0 + cw - sw - 12, sy = y0 + 10;
        boolean sHov = Render2D.hovered(mx, my, sx, sy, sw, sh);
        float sh2 = searchHover.target(sHov || searchFocused ? 1f : 0f).get();
        int border = searchFocused ? Theme.accent() : ColorUtil.lerp(Theme.line(), Render2D.withAlpha(Theme.text(), 0.2f), sh2);
        Render2D.roundRectOutline(ctx, sx, sy, sw, sh, 6, 1, border, Theme.deep());
        if (search.isEmpty()) {
            Render2D.text(ctx, "Поиск модулей", sx + 8, sy + 6, Theme.text3(), false);
        } else {
            Render2D.text(ctx, Render2D.trim(search, sw - 20), sx + 8, sy + 6, Theme.text(), false);
        }
        if (searchFocused && (System.currentTimeMillis() / 500) % 2 == 0) {
            float cxp = sx + 8 + Math.min(sw - 18, Render2D.width(search)) + (search.isEmpty() ? 0 : 1);
            Render2D.rect(ctx, cxp, sy + 5, 1, 9, Theme.text());
        }

        // list
        float lx = cx0 + 12, ly = y0 + 40, lw = cw - 24, lh = H - 40 - 10;
        List<Module> mods = visibleModules();
        float total = mods.size() * (ROW_H + ROW_GAP);
        float maxScroll = Math.max(0, total - lh);
        scroll = Math.max(0, Math.min(maxScroll, scroll));
        float sc = scrollAnim.target(scroll).get();

        Render2D.scissor(ctx, lx - 2, ly, lw + 4, lh);
        float y = ly - sc;
        boolean paneOpen = paneAnim.peek() > 0.5f;
        int i = 0;
        for (Module m : mods) {
            Row r = rows.computeIfAbsent(m, Row::new);
            r.y = y;
            float ap = r.appear.target(1f).get();
            boolean vis = Render2D.compat() ? (y >= ly - 0.5f && y + ROW_H <= ly + lh + 0.5f) : (y + ROW_H >= ly && y <= ly + lh);
            if (vis) {
                boolean hov = !paneOpen && Render2D.hovered(mx, my, lx, y, lw, ROW_H) && my >= ly && my <= ly + lh;
                drawRow(ctx, r, lx, y + (1f - ap) * 6f, lw, hov, mx, my, ap);
            }
            y += ROW_H + ROW_GAP;
            i++;
        }
        if (mods.isEmpty()) {
            Render2D.textCentered(ctx, "Ничего не найдено", lx + lw / 2f, ly + 40, Theme.text3(), false);
        }
        Render2D.endScissor(ctx);

        // scrollbar
        if (maxScroll > 0) {
            float th = Math.max(20, lh * lh / total);
            float ty = ly + (lh - th) * (sc / maxScroll);
            Render2D.roundRect(ctx, cx0 + cw - 6, ty, 2, th, 1, Render2D.withAlpha(Theme.text(), 0.18f));
        }
    }

    private void drawRow(DrawContext ctx, Row r, float x, float y, float w, boolean hov, double mx, double my, float ap) {
        Module m = r.m;
        float hv = r.hover.target(hov ? 1f : 0f).get();
        float pr = r.press.target(pressedRow == r && hov ? 1f : 0f).get();
        float k = r.on.target(m.isEnabled() ? 1f : 0f).get();

        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = old * ap;
        float s = 1f - 0.03f * pr;
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(x + w / 2f, y + ROW_H / 2f);
        ctx.getMatrices().scale(s, s);
        ctx.getMatrices().translate(-(x + w / 2f), -(y + ROW_H / 2f));

        Render2D.roundRect(ctx, x, y, w, ROW_H, 8, ColorUtil.lerp(Theme.card(), Theme.raised(), hv * 0.7f));

        boolean desc = ModuleManager.clickGui.descriptions.on();
        float tx = x + 11;
        float rightW = 20 + 12 + 18;
        String name = m.getName();
        Render2D.text(ctx, name, tx, desc ? y + 7 : y + 12, Theme.text(), false);
        float after = tx + Render2D.width(name) + 6;
        if (m.getKey() >= 0) {
            ctx.getMatrices().pushMatrix();
            Widgets.keycap(ctx, Widgets.keyName(m.getKey()), after, desc ? y + 4 : y + 9, false);
            ctx.getMatrices().popMatrix();
        }
        if (desc) {
            Render2D.text(ctx, Render2D.trim(m.getDescription(), w - 22 - rightW), tx, y + 19, Theme.text3(), false);
        }

        // settings chevron
        float chx = x + w - 20 - 12 - 14;
        boolean chHov = hov && mx >= chx - 4 && mx <= chx + 12;
        float ch = r.chev.target(chHov ? 1f : 0f).get();
        if (ch > 0.01f) Render2D.roundRect(ctx, chx - 4, y + 8, 16, 16, 5, Render2D.withAlpha(Theme.deep(), ch));
        Render2D.text(ctx, "\u22EF", chx, y + 12, ColorUtil.lerp(Theme.text3(), Theme.text(), ch), false);

        if (m.isToggleable()) Widgets.toggle(ctx, x + w - 20 - 10, y + (ROW_H - 11) / 2f, k, hv);
        ctx.getMatrices().popMatrix();
        Render2D.globalAlpha = old;
    }

    private void drawPane(DrawContext ctx, float x0, float y0, double mx, double my) {
        float a = paneAnim.get();
        if (a < 0.005f || paneShown == null) {
            if (pane == null) paneShown = null;
            return;
        }
        Module m = paneShown;
        float e = Anim.easeOutCubic(a);
        // dim content under the pane
        Render2D.roundRect(ctx, x0 + SIDE + 1, y0 + 1, W - SIDE - 2, H - 2, 13, Render2D.withAlpha(Theme.bg(), 0.55f * e));

        float px = x0 + W - PANE_W * e - 0f, py = y0;
        float pw = PANE_W;
        Render2D.scissor(ctx, x0 + SIDE, y0, W - SIDE, H);
        Render2D.roundRect(ctx, px + 1, py + 1, pw - 2, H - 2, 13, Theme.card());
        Render2D.rect(ctx, px, py + 1, 1, H - 2, Theme.line());

        float old = Render2D.globalAlpha;
        Render2D.globalAlpha = old * Math.min(1f, a * 1.4f);
        float ix = px + 14, iw = pw - 28;

        // header: back, name, switch
        boolean backHov = Render2D.hovered(mx, my, px + 8, py + 10, 16, 18);
        Render2D.text(ctx, "\u2039", px + 12, py + 15, backHov ? Theme.text() : Theme.text3(), false, 1.3f);
        Render2D.text(ctx, Render2D.trim(m.getName(), iw - 44), ix + 10, py + 15, Theme.text(), false, 1.15f);
        if (m.isToggleable()) {
            float k = paneToggle.target(m.isEnabled() ? 1f : 0f).get();
            Widgets.toggle(ctx, px + pw - 14 - 20, py + 15, k, 0);
        }

        float y = py + 34;
        // description (wrapped, up to 3 lines)
        List<String> lines = wrap(m.getDescription(), iw, 3);
        for (String l : lines) {
            Render2D.text(ctx, l, ix, y, Theme.text2(), false);
            y += 11;
        }
        y += 5;

        // keybind row
        boolean bh = Render2D.hovered(mx, my, ix, y, iw, 18);
        float bhv = bindHover.target(bh ? 1f : 0f).get();
        Render2D.text(ctx, "Клавиша", ix, y + 5, ColorUtil.lerp(Theme.text2(), Theme.text(), bhv), false);
        String kl = bindListening ? "Нажмите…" : Widgets.keyName(m.getKey());
        Widgets.keycap(ctx, kl, ix + iw - Widgets.keycapWidth(kl), y + 2, bindListening);
        y += 22;
        Render2D.rect(ctx, ix, y, iw, 1, Theme.line());
        y += 7;

        // settings list
        float listTop = y, listH = py + H - 10 - y;
        float total = 0;
        for (SettingComp c : paneComps) if (c.setting.isVisible()) total += c.height() + 3;
        float maxScroll = Math.max(0, total - listH);
        paneScroll = Math.max(0, Math.min(maxScroll, paneScroll));
        float sc = paneScrollAnim.target(paneScroll).get();
        Render2D.endScissor(ctx);
        Render2D.scissor(ctx, ix - 4, listTop, iw + 8, listH);
        float sy = listTop - sc;
        for (SettingComp c : paneComps) {
            if (!c.setting.isVisible()) continue;
            if (!Render2D.compat() || (sy >= listTop - 0.5f && sy + c.height() <= listTop + listH + 0.5f))
                c.render(ctx, ix, sy, iw, mx, my);
            sy += c.height() + 3;
        }
        if (paneComps.isEmpty()) Render2D.text(ctx, "Настроек нет", ix, listTop + 2, Theme.text3(), false);
        Render2D.endScissor(ctx);
        if (maxScroll > 0) {
            float th = Math.max(16, listH * listH / total);
            float ty = listTop + (listH - th) * (sc / maxScroll);
            Render2D.roundRect(ctx, px + pw - 6, ty, 2, th, 1, Render2D.withAlpha(Theme.text(), 0.18f));
        }
        Render2D.globalAlpha = old;
    }

    private static List<String> wrap(String text, float maxW, int maxLines) {
        List<String> out = new ArrayList<>();
        StringBuilder line = new StringBuilder();
        for (String word : text.split(" ")) {
            String test = line.isEmpty() ? word : line + " " + word;
            if (Render2D.width(test) > maxW && !line.isEmpty()) {
                out.add(line.toString());
                line = new StringBuilder(word);
                if (out.size() == maxLines) break;
            } else {
                line = new StringBuilder(test);
            }
        }
        if (out.size() < maxLines && !line.isEmpty()) out.add(line.toString());
        if (out.size() == maxLines) out.set(maxLines - 1, Render2D.trim(out.get(maxLines - 1), maxW));
        return out;
    }

    // ------------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (closeTime >= 0) return true;
        double mx = lx(mouseX), my = ly(mouseY);
        float x0 = x0(), y0 = y0();

        if (bindListening) {
            // mouse click cancels listening
            bindListening = false;
            return true;
        }

        // outside the window closes the pane, otherwise nothing
        if (!Render2D.hovered(mx, my, x0, y0, W, H)) {
            if (pane != null) closePane();
            searchFocused = false;
            return true;
        }

        // settings pane
        if (pane != null) {
            float px = x0 + W - PANE_W;
            if (mx >= px) {
                if (Render2D.hovered(mx, my, px + 8, y0 + 10, 16, 18)) { closePane(); Widgets.click(); return true; }
                if (pane.isToggleable() && Render2D.hovered(mx, my, px + PANE_W - 14 - 22, y0 + 12, 24, 16)) {
                    pane.toggle(); Widgets.click(); return true;
                }
                float iw = PANE_W - 28;
                float by = y0 + 34 + wrap(pane.getDescription(), iw, 3).size() * 11 + 5;
                if (Render2D.hovered(mx, my, px + 14, by, iw, 18)) {
                    bindListening = true;
                    Widgets.click();
                    return true;
                }
                for (SettingComp c : paneComps) {
                    if (!c.setting.isVisible()) continue;
                    if (c.mouseClicked(mx, my, button)) {
                        if (c.isDragging()) dragging = c;
                        return true;
                    }
                }
                return true;
            } else if (mx >= x0 + SIDE) {
                closePane();
                return true;
            }
        }

        // sidebar
        if (mx < x0 + SIDE) {
            float y = y0 + 50;
            for (Category c : Category.values()) {
                if (Render2D.hovered(mx, my, x0 + 8, y, SIDE - 16, 19)) {
                    section = c;
                    search = "";
                    searchFocused = false;
                    scroll = 0;
                    scrollAnim.set(0);
                    for (Row r : rows.values()) r.appear.set(0f);
                    if (pane != null) closePane();
                    Widgets.click();
                    return true;
                }
                y += 22;
            }
            float by = y0 + H - 74;
            if (Render2D.hovered(mx, my, x0 + 8, by, SIDE - 16, 19)) {
                Widgets.click();
                if (client != null) client.setScreen(new HudEditorScreen(this));
                return true;
            }
            if (Render2D.hovered(mx, my, x0 + 8, by + 22, SIDE - 16, 19)) {
                Widgets.click();
                if (pane == ModuleManager.clickGui) closePane(); else openPane(ModuleManager.clickGui);
                return true;
            }
            // drag window by the sidebar header
            if (my < y0 + 34) startWindowDrag(mouseX, mouseY);
            return true;
        }

        // search field
        float cw = W - SIDE, sx = x0 + SIDE + cw - 136 - 12, sy = y0 + 10;
        if (Render2D.hovered(mx, my, sx, sy, 136, 19)) {
            searchFocused = true;
            return true;
        }
        searchFocused = false;

        // header area drags the window
        if (my < y0 + 36) {
            startWindowDrag(mouseX, mouseY);
            return true;
        }

        // module rows
        float lx = x0 + SIDE + 12, lw = cw - 24, ly = y0 + 40, lh = H - 50;
        if (my < ly || my > ly + lh) return true;
        for (Module m : visibleModules()) {
            Row r = rows.get(m);
            if (r == null || !Render2D.hovered(mx, my, lx, r.y, lw, ROW_H)) continue;
            float chx = lx + lw - 20 - 12 - 14;
            boolean onChevron = mx >= chx - 4 && mx <= chx + 12;
            if (button == 1 || onChevron || !m.isToggleable()) {
                openPane(m);
            } else if (button == 0) {
                pressedRow = r;
                m.toggle();
            } else if (button == 2) {
                openPane(m);
                bindListening = true;
            }
            Widgets.click();
            return true;
        }
        return true;
    }

    private void startWindowDrag(double mouseX, double mouseY) {
        draggingWindow = true;
        dragStartX = mouseX;
        dragStartY = mouseY;
        dragOffX = offX;
        dragOffY = offY;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null) dragging.release();
        dragging = null;
        draggingWindow = false;
        pressedRow = null;
        for (SettingComp c : paneComps) c.release();
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dx, double dy) {
        if (draggingWindow) {
            offX = dragOffX + (float) (mouseX - dragStartX);
            offY = dragOffY + (float) (mouseY - dragStartY);
            clampWindow();
            return true;
        }
        if (dragging != null) dragging.drag(lx(mouseX));
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double h, double v) {
        double mx = lx(mouseX);
        if (pane != null && mx >= x0() + W - PANE_W) paneScroll -= (float) v * 22;
        else scroll -= (float) v * 26;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (closeTime >= 0) return true;
        if (bindListening && pane != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) pane.setKey(-1);
            else pane.setKey(keyCode);
            bindListening = false;
            return true;
        }
        if (searchFocused) {
            if (keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                if (!search.isEmpty()) search = search.substring(0, search.length() - 1);
                scroll = 0;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
                searchFocused = false;
                return true;
            }
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (searchFocused || !search.isEmpty()) { search = ""; searchFocused = false; return true; }
            if (pane != null) { closePane(); return true; }
            close();
            return true;
        }
        if (KeyBindingHelper.getBoundKeyOf(VisualsClient.menuKey).getCode() == keyCode && !searchFocused) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        if (bindListening) return true;
        if (!searchFocused && pane == null && !Character.isWhitespace(chr)) searchFocused = true;
        if (searchFocused && chr >= 32 && search.length() < 32) {
            search += chr;
            scroll = 0;
            if (pane != null) closePane();
            return true;
        }
        return false;
    }

    @Override
    public void close() {
        if (closeTime < 0) {
            closeTime = System.currentTimeMillis();
            ConfigManager.save();
        }
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    // ------------------------------------------------------------------ persistence
    public static JsonObject saveState() {
        JsonObject o = new JsonObject();
        o.addProperty("section", section.name());
        o.addProperty("x", offX);
        o.addProperty("y", offY);
        return o;
    }

    public static void loadState(JsonObject o) {
        try {
            if (o.has("section")) section = Category.valueOf(o.get("section").getAsString());
            if (o.has("x")) offX = o.get("x").getAsFloat();
            if (o.has("y")) offY = o.get("y").getAsFloat();
        } catch (Exception ignored) {}
    }
}
