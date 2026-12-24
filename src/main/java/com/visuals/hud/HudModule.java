package com.visuals.hud;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.NumberSetting;
import net.minecraft.client.gui.DrawContext;

/**
 * A movable HUD element. Position is stored as a fraction of the free space (0..1) so
 * elements stick to the edge they were placed at, on any screen size.
 */
public abstract class HudModule extends Module {
    public final NumberSetting posX, posY;
    public float lastW = 60, lastH = 14;
    public float drawX, drawY;
    public final double defX, defY;

    protected HudModule(String name, String description, double defX, double defY) {
        super(name, description, Category.HUD);
        this.defX = defX;
        this.defY = defY;
        posX = add(new NumberSetting("pos.x", defX, 0, 1, 0.0001)).visibleWhen(() -> false);
        posY = add(new NumberSetting("pos.y", defY, 0, 1, 0.0001)).visibleWhen(() -> false);
    }

    /** Draws at (x, y) and returns {width, height}, or null if there is nothing to show. */
    public abstract float[] draw(DrawContext ctx, float x, float y, boolean preview);

    /** Right-aligned content when the element sits in the right half. */
    public boolean rightSide() { return posX.get() > 0.5; }

    public void place(int sw, int sh) {
        drawX = (float) (posX.get() * Math.max(0, sw - lastW));
        drawY = (float) (posY.get() * Math.max(0, sh - lastH));
    }

    /** True while the user has never moved this element, so it may be auto-stacked. */
    public boolean atDefault() {
        return Math.abs(posX.get() - defX) < 1e-4 && Math.abs(posY.get() - defY) < 1e-4;
    }

    public void moveTo(float x, float y, int sw, int sh) {
        float fw = Math.max(1, sw - lastW), fh = Math.max(1, sh - lastH);
        posX.set((double) Math.max(0, Math.min(1, x / fw)));
        posY.set((double) Math.max(0, Math.min(1, y / fh)));
    }
}
