package dev.helm.attack;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public final class MobRange {

    private MobRange() {
    }

    public static double across(LocalPlayer player, Entity mob) {
        double along = player.getX() - mob.getX();
        double over = player.getZ() - mob.getZ();
        return Math.sqrt(along * along + over * over);
    }
}
