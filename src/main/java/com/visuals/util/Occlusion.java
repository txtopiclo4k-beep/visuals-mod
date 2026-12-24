package com.visuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.WeakHashMap;

/**
 * Cheap occlusion culling: casts a few voxel rays from the camera to an object and checks whether
 * all of them hit an opaque full block. Results are cached for a short time so the cost per frame
 * stays tiny even with hundreds of mobs and chests.
 */
public final class Occlusion {
    private static final WeakHashMap<Object, long[]> CACHE = new WeakHashMap<>();
    private static final BlockPos.Mutable M = new BlockPos.Mutable();

    private Occlusion() {}

    /** True if the box is hidden behind blocks. {@code key} identifies the object for caching. */
    public static boolean hidden(Object key, Box box, Vec3d cam, long cacheMs) {
        long now = System.currentTimeMillis();
        long[] c = CACHE.get(key);
        if (c != null && now - c[0] < cacheMs) return c[1] == 1;
        boolean h = compute(box, cam);
        if (c == null) CACHE.put(key, new long[]{now, h ? 1 : 0});
        else { c[0] = now; c[1] = h ? 1 : 0; }
        return h;
    }

    private static boolean compute(Box b, Vec3d cam) {
        World w = MinecraftClient.getInstance().world;
        if (w == null) return false;
        if (b.expand(0.5).contains(cam)) return false;
        double cx = (b.minX + b.maxX) / 2, cy = (b.minY + b.maxY) / 2, cz = (b.minZ + b.maxZ) / 2;
        double ex = (b.maxX - b.minX) * 0.45, ey = (b.maxY - b.minY) * 0.45, ez = (b.maxZ - b.minZ) * 0.45;
        double[][] pts = {
                {cx, cy, cz}, {cx, b.maxY - 0.05, cz},
                {cx - ex, cy - ey, cz - ez}, {cx + ex, cy - ey, cz + ez},
                {cx - ex, cy + ey, cz + ez}, {cx + ex, cy + ey, cz - ez}};
        for (double[] p : pts) if (clear(w, cam.x, cam.y, cam.z, p[0], p[1], p[2])) return false;
        return true;
    }

    /** 3D DDA through the voxel grid; false as soon as an opaque full cube is hit. */
    private static boolean clear(World w, double x0, double y0, double z0, double x1, double y1, double z1) {
        double dx = x1 - x0, dy = y1 - y0, dz = z1 - z0;
        int x = (int) Math.floor(x0), y = (int) Math.floor(y0), z = (int) Math.floor(z0);
        int tx = (int) Math.floor(x1), ty = (int) Math.floor(y1), tz = (int) Math.floor(z1);
        int sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1;
        double tdx = dx == 0 ? Double.MAX_VALUE : Math.abs(1 / dx);
        double tdy = dy == 0 ? Double.MAX_VALUE : Math.abs(1 / dy);
        double tdz = dz == 0 ? Double.MAX_VALUE : Math.abs(1 / dz);
        double tmx = dx == 0 ? Double.MAX_VALUE : ((sx > 0 ? (x + 1 - x0) : (x0 - x)) * tdx);
        double tmy = dy == 0 ? Double.MAX_VALUE : ((sy > 0 ? (y + 1 - y0) : (y0 - y)) * tdy);
        double tmz = dz == 0 ? Double.MAX_VALUE : ((sz > 0 ? (z + 1 - z0) : (z0 - z)) * tdz);
        for (int i = 0; i < 256; i++) {
            if (x == tx && y == ty && z == tz) return true;
            if (tmx < tmy && tmx < tmz) { x += sx; tmx += tdx; }
            else if (tmy < tmz) { y += sy; tmy += tdy; }
            else { z += sz; tmz += tdz; }
            if (x == tx && y == ty && z == tz) return true;
            M.set(x, y, z);
            if (w.getBlockState(M).isOpaqueFullCube()) return false;
        }
        return true;
    }

    /** True if the point is behind the camera (outside a wide cone around the view direction). */
    public static boolean behind(Vec3d p, Vec3d cam, Vec3d look) {
        Vec3d d = p.subtract(cam);
        double len = d.length();
        if (len < 3) return false;
        return d.dotProduct(look) / len < -0.2;
    }
}
