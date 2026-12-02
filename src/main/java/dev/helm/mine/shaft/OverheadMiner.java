package dev.helm.mine.shaft;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import dev.helm.aim.Aim;
import dev.helm.aim.BlockDistance;
import dev.helm.aim.BlockReach;
import dev.helm.aim.LookController;
import dev.helm.control.Control;
import dev.helm.navigate.Pilot;
import dev.helm.setting.LookSettings;
import dev.helm.tools.BlockAvoidList;
import dev.helm.tools.ToolChooser;

public final class OverheadMiner {

    private OverheadMiner() {
    }

    public static boolean work(Pilot pilot, OverheadSpot spot, LocalPlayer player,
                               LookSettings look) {
        BlockPos target = spot.block();
        if (player.level().getBlockState(target).isAir()) {
            return false;
        }
        if (BlockDistance.nearest(player, target, player.isCrouching())
                > look.blockReachDistance()) {
            return false;
        }
        Aim aim = BlockReach.towards(player, target, look, false);
        if (aim == null) {
            return clearObstruction(pilot, player, target, look);
        }
        dev.helm.tools.ToolChooser.forBlock(target);
        LookController.instance().aimAt(aim, true);
        if (!onBlock(player, target, look)) {
            return false;
        }
        pilot.controls().set(Control.ATTACK, true);
        return true;
    }

    /**
     * A wanted block can be in reach and still not hittable: a leaf, a vine or a run of stone
     * sits in the way. Turn toward the target anyway, then break the first thing the ray meets
     * so the next tick can see past it. The target itself is never broken here; only what hides
     * it, and only while that thing is cheap to remove and not on the avoid list.
     */
    private static boolean clearObstruction(Pilot pilot, LocalPlayer player, BlockPos target,
                                            LookSettings look) {
        Aim glance = BlockReach.glance(player, target);
        LookController.instance().aimAt(glance, true);
        BlockHitResult hit = BlockReach.firstHit(player, glance, look.blockReachDistance(), false);
        if (hit == null) {
            return false;
        }
        BlockPos obstruction = hit.getBlockPos();
        if (obstruction.equals(target)) {
            return false;
        }
        BlockState state = player.level().getBlockState(obstruction);
        if (state.isAir() || !state.getFluidState().isEmpty()
                || BlockAvoidList.contains(state.getBlock())) {
            return false;
        }
        Aim atObstruction = BlockReach.towards(player, obstruction, look, false);
        if (atObstruction == null) {
            return false;
        }
        ToolChooser.forBlock(obstruction);
        LookController.instance().aimAt(atObstruction, true);
        if (!onBlock(player, obstruction, look)) {
            return false;
        }
        pilot.controls().set(Control.ATTACK, true);
        return true;
    }

    private static boolean onBlock(LocalPlayer player, BlockPos block, LookSettings look) {
        Aim held = LookController.instance().effective();
        if (held == null) {
            return false;
        }
        var trace = BlockReach.trace(player, held, look, player.isCrouching());
        return trace != null
                && trace.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                && ((net.minecraft.world.phys.BlockHitResult) trace).getBlockPos().equals(block);
    }
}
