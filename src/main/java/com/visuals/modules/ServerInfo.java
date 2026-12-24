package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;

public class ServerInfo extends HudModule {

    public final BoolSetting players = add(new BoolSetting("Игроки онлайн", true));
    public final BoolSetting ping = add(new BoolSetting("Пинг", true));

    public ServerInfo() {
        super("ServerInfo", "Адрес сервера, онлайн и пинг.", 0.008, 0.16);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        net.minecraft.client.network.ServerInfo si = mc.getCurrentServerEntry();
        String addr = mc.isInSingleplayer() ? "Одиночная игра" : si != null ? si.address : "Сервер";
        StringBuilder rest = new StringBuilder();
        if (players.on() && mc.getNetworkHandler() != null) rest.append(mc.getNetworkHandler().getPlayerList().size()).append(" онлайн");
        if (ping.on() && mc.getNetworkHandler() != null) {
            PlayerListEntry e = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            if (rest.length() > 0) rest.append("  ·  ");
            rest.append(e == null ? 0 : e.getLatency()).append(" ms");
        }
        String r = rest.toString();
        float w = Render2D.width(addr) + (r.isEmpty() ? 0 : Render2D.width(r) + 12) + 14, h = 15;
        HudStyle.panel(ctx, x, y, w, h);
        Render2D.text(ctx, addr, x + 7, y + 4, Theme.text(), false);
        if (!r.isEmpty()) Render2D.text(ctx, r, x + 7 + Render2D.width(addr) + 10, y + 4, Theme.text3(), false);
        return new float[]{w, h};
    }
}
