package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.ColorSetting;
import com.visuals.setting.NumberSetting;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class JumpCircles extends Module {
    public final ColorSetting color = add(new ColorSetting("Color", 0xFF8B5CF6));
    public final NumberSetting radius = add(new NumberSetting("Radius", 1.2, 0.3, 3.0, 0.1));
    public final NumberSetting thickness = add(new NumberSetting("Thickness", 0.12, 0.02, 0.5, 0.01));
    public final NumberSetting lifetime = add(new NumberSetting("Lifetime", 1.0, 0.3, 3.0, 0.1));

    public static final class Circle {
        public final Vec3d pos;
        public final long born;
        Circle(Vec3d pos) { this.pos = pos; this.born = System.currentTimeMillis(); }
    }

    public final List<Circle> circles = new ArrayList<>();
    private boolean wasOnGround = true;

    public JumpCircles() {
        super("JumpCircles", "Draws an expanding ring on the ground every time you jump.", Category.RENDER);
    }

    @Override
    public void onTick() {
        if (mc.player == null) return;
        boolean onGround = mc.player.isOnGround();
        if (wasOnGround && !onGround && mc.player.getVelocity().y > 0.1) {
            circles.add(new Circle(mc.player.getPos().add(0, 0.02, 0)));
        }
        wasOnGround = onGround;
        long life = (long) (lifetime.get() * 1000);
        Iterator<Circle> it = circles.iterator();
        while (it.hasNext()) if (System.currentTimeMillis() - it.next().born > life) it.remove();
    }

    @Override
    protected void onDisable() {
        circles.clear();
    }
}
