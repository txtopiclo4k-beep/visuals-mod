package com.visuals.modules;

import com.visuals.hud.HudModule;
import com.visuals.hud.HudStyle;
import com.visuals.setting.*;
import com.visuals.util.*;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.BlockPos;
import java.util.ArrayList;
import java.util.List;

public class Coordinates extends HudModule {

    public final BoolSetting nether = add(new BoolSetting("Координаты Незера", true));
    public final BoolSetting direction = add(new BoolSetting("Направление", true));
    public final BoolSetting biome = add(new BoolSetting("Биом", true));

    public Coordinates() {
        super("Coordinates", "Координаты, координаты в Незере, направление взгляда и биом.", 0.008, 0.40);
    }

    @Override
    public float[] draw(DrawContext ctx, float x, float y, boolean preview) {
        List<String[]> rows = new ArrayList<>();
        var p = mc.player;
        rows.add(new String[]{"XYZ", String.format("%d  %d  %d", p.getBlockX(), p.getBlockY(), p.getBlockZ())});
        if (nether.on()) {
            boolean inNether = mc.world.getRegistryKey() == net.minecraft.world.World.NETHER;
            double f = inNether ? 8 : 0.125;
            rows.add(new String[]{inNether ? "Мир" : "Незер", String.format("%d  %d", (int) Math.floor(p.getX() * f), (int) Math.floor(p.getZ() * f))});
        }
        if (direction.on()) {
            String d = switch (p.getHorizontalFacing()) {
                case NORTH -> "Север  -Z";
                case SOUTH -> "Юг  +Z";
                case WEST -> "Запад  -X";
                default -> "Восток  +X";
            };
            rows.add(new String[]{"Взгляд", d});
        }
        if (biome.on()) {
            String b = mc.world.getBiome(BlockPos.ofFloored(p.getPos())).getKey()
                    .map(k -> k.getValue().getPath().replace('_', ' ')).orElse("?");
            rows.add(new String[]{"Биом", b});
        }
        float lw = 0, vw = 0;
        for (String[] r : rows) { lw = Math.max(lw, Render2D.width(r[0])); vw = Math.max(vw, Render2D.width(r[1])); }
        float w = lw + vw + 22, h = rows.size() * 11 + 8;
        HudStyle.panel(ctx, x, y, w, h);
        float ry = y + 5;
        for (String[] r : rows) {
            Render2D.text(ctx, r[0], x + 7, ry, Theme.text3(), false);
            Render2D.text(ctx, r[1], x + 15 + lw, ry, Theme.text(), false);
            ry += 11;
        }
        return new float[]{w, h};
    }
}
