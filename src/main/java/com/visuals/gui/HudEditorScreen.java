package com.visuals.gui;

import com.visuals.config.ConfigManager;
import com.visuals.hud.HudModule;
import com.visuals.hud.HudRenderer;
import com.visuals.module.Module;
import com.visuals.module.ModuleManager;
import com.visuals.util.Render2D;
import com.visuals.util.Theme;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Drag HUD elements around. Elements snap to the screen centre lines. */
public class HudEditorScreen extends Screen {
    private final Screen parent;
    private HudModule dragging;
    private float grabX, grabY;
    private boolean snapX, snapY;

    public HudEditorScreen(Screen parent) {
        super(Text.literal("HUD"));
        this.parent = parent;
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {}

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x50000000);
        int line = Render2D.withAlpha(Theme.text(), 0.10f);
        Render2D.rect(ctx, width / 2f - 0.5f, 0, 1, height, snapX ? Theme.accent() : line);
        Render2D.rect(ctx, 0, height / 2f - 0.5f, width, 1, snapY ? Theme.accent() : line);

        HudRenderer.renderEditor(ctx);
        for (Module m : ModuleManager.all()) {
            if (!(m instanceof HudModule h) || !h.isEnabled()) continue;
            boolean hov = h == dragging || Render2D.hovered(mouseX, mouseY, h.drawX, h.drawY, h.lastW, h.lastH);
            int c = hov ? Theme.accent() : Render2D.withAlpha(Theme.text(), 0.35f);
            outline(ctx, h.drawX - 2, h.drawY - 2, h.lastW + 4, h.lastH + 4, c);
            if (hov) Render2D.text(ctx, h.getName(), h.drawX, h.drawY - 12, Theme.text(), true);
        }

        String hint = "Перетаскивайте элементы  ·  ПКМ скрыть  ·  Esc назад";
        float hw = Render2D.width(hint) + 20;
        Render2D.roundRect(ctx, width / 2f - hw / 2f, height - 64, hw, 17, 6, Render2D.withAlpha(Theme.bg(), 0.92f));
        Render2D.textCentered(ctx, hint, width / 2f, height - 59, Theme.text2(), false);
    }

    private static void outline(DrawContext ctx, float x, float y, float w, float h, int c) {
        Render2D.rect(ctx, x, y, w, 1, c);
        Render2D.rect(ctx, x, y + h - 1, w, 1, c);
        Render2D.rect(ctx, x, y, 1, h, c);
        Render2D.rect(ctx, x + w - 1, y, 1, h, c);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        HudModule top = null;
        for (Module m : ModuleManager.all()) {
            if (m instanceof HudModule h && h.isEnabled() && Render2D.hovered(mx, my, h.drawX - 2, h.drawY - 2, h.lastW + 4, h.lastH + 4)) top = h;
        }
        if (top == null) return true;
        if (button == 1) {
            top.setEnabled(false);
            return true;
        }
        dragging = top;
        top.moveTo(top.drawX, top.drawY, width, height); // pin it where it is shown now
        grabX = (float) mx - top.drawX;
        grabY = (float) my - top.drawY;
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging == null) return true;
        float x = (float) mx - grabX, y = (float) my - grabY;
        float cxp = x + dragging.lastW / 2f, cyp = y + dragging.lastH / 2f;
        snapX = Math.abs(cxp - width / 2f) < 4;
        snapY = Math.abs(cyp - height / 2f) < 4;
        if (snapX) x = width / 2f - dragging.lastW / 2f;
        if (snapY) y = height / 2f - dragging.lastH / 2f;
        dragging.moveTo(x, y, width, height);
        dragging.place(width, height);
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        snapX = snapY = false;
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() {
        ConfigManager.save();
        if (client != null) client.setScreen(parent instanceof ClickGuiScreen ? new ClickGuiScreen() : null);
    }

    @Override
    public boolean shouldPause() { return false; }
}
