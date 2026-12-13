package com.example.rangehighlight;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class RangeCheck {
    public static final double REACH = 3.0;
    private RangeCheck() {}

    public static boolean inRange(Entity target) {
        Minecraft mc = Minecraft.getInstance();
        Player me = mc.player;
        if (me == null || target == me) return false;
        if (!(target instanceof LivingEntity living) || !living.isAlive()) return false;
        if (!(target instanceof Monster) && !(target instanceof Player)) return false;

        Vec3 eye = me.getEyePosition();
        AABB box = target.getBoundingBox();
        double x = Math.max(box.minX, Math.min(eye.x, box.maxX));
        double y = Math.max(box.minY, Math.min(eye.y, box.maxY));
        double z = Math.max(box.minZ, Math.min(eye.z, box.maxZ));
        return eye.distanceToSqr(x, y, z) <= REACH * REACH;
    }
}
