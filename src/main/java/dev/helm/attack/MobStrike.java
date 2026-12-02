package dev.helm.attack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

public final class MobStrike {

    private MobStrike() {
    }

    public static boolean throwAt(LocalPlayer player, Entity mob) {
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        MultiPlayerGameMode mode = client.gameMode;
        if (player == null || mob == null || level == null || mode == null || mode.isSpectator()) {
            return false;
        }
        if (player.isHandsBusy() || !mob.isAttackable() || !mob.isAlive()) {
            return false;
        }
        ItemStack held = player.getItemInHand(InteractionHand.MAIN_HAND);
        if (!held.isItemEnabled(level.enabledFeatures())
                || player.cannotAttackWithItem(held, 0)) {
            return false;
        }
        mode.attack(player, mob);
        player.swing(InteractionHand.MAIN_HAND,
                player.getItemInHand(InteractionHand.MAIN_HAND).getAttackAnimation(), false);
        return true;
    }
}
