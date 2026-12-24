package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.client.option.Perspective;

public class Freelook extends Module {
    public final BoolSetting thirdPerson = add(new BoolSetting("Камера сзади", true));
    public boolean active;
    public float yaw, pitch;
    private Perspective before;

    public Freelook() {
        super("Freelook", "Осмотреться вокруг, не поворачивая персонажа (зажмите Left Alt).", Category.RENDER);
        setEnabled(true);
    }

    @Override public boolean showInList() { return false; }

    public void update(boolean down) {
        if (!isEnabled() || mc.player == null) down = false;
        if (down && !active) {
            active = true;
            yaw = mc.player.getYaw();
            pitch = mc.player.getPitch();
            before = mc.options.getPerspective();
            if (thirdPerson.on() && before.isFirstPerson()) mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
        } else if (!down && active) {
            active = false;
            if (before != null) mc.options.setPerspective(before);
        }
    }

    public void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = Math.max(-90, Math.min(90, pitch + (float) dy * 0.15f));
    }
}
