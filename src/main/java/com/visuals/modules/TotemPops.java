package com.visuals.modules;

import com.visuals.module.Category;
import com.visuals.module.Module;
import com.visuals.setting.*;
import net.minecraft.entity.Entity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TotemPops extends Module {
    public final BoolSetting chat = add(new BoolSetting("Писать в чат", false));
    public final BoolSetting self = add(new BoolSetting("Свои тотемы", true));
    private final Map<UUID, Integer> pops = new HashMap<>();

    public TotemPops() {
        super("TotemPops", "Сообщает, когда игрок рядом потратил тотем, и считает сколько.", Category.CLIENT);
    }

    public void onPop(Entity e) {
        if (e == mc.player && !self.on()) return;
        int n = pops.merge(e.getUuid(), 1, Integer::sum);
        String name = e.getName().getString();
        Notifications.push("Тотем", name + " потерял тотем (" + n + ")", 3);
        if (chat.on() && mc.player != null) {
            mc.player.sendMessage(Text.literal("[Visuals] ").formatted(Formatting.GOLD)
                    .append(Text.literal(name + " потерял тотем (" + n + ")").formatted(Formatting.GRAY)), false);
        }
    }

    public void onDeath(Entity e) { pops.remove(e.getUuid()); }
}
