package com.example.rangehighlight;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class RangeCheck {
    /** Alcance de ataque en supervivencia (bloques). */
    public static final double REACH = 3.0;

    private RangeCheck() {}

    public static boolean inRange(Entity target) {
        MinecraftClient mc = MinecraftClient.getInstance();
        PlayerEntity me = mc.player;
        if (me == null || target == me) return false;
        if (!(target instanceof LivingEntity living) || !living.isAlive()) return false;
        if (!(target instanceof Monster) && !(target instanceof PlayerEntity)) return false;

        Vec3d eye = me.getEyePos();
        Box b = target.getBoundingBox();
        double cx = MathHelper.clamp(eye.x, b.minX, b.maxX);
        double cy = MathHelper.clamp(eye.y, b.minY, b.maxY);
        double cz = MathHelper.clamp(eye.z, b.minZ, b.maxZ);
        return eye.squaredDistanceTo(cx, cy, cz) <= REACH * REACH;
    }
}
