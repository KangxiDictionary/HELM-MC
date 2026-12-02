package dev.helm.mine.shaft;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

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

/**
 * Mines a wanted block the moment one is within reach, from any direction.
 *
 * <p>Walking a route to a block can only ever finish at the spot the route picked. A block
 * hanging in a canopy is often hittable from somewhere else first, so every tick the miner
 * looks at what is already in reach and swings at it instead of insisting on the route. When
 * the block itself is hidden, the first thing in the way is broken instead, which is what
 * lets a target behind leaves or stone be worked at layer by layer.</p>
 */
public final class ReachMiner {

    private static final int ATTEMPTS = 4;

    private ReachMiner() {
    }

    public static boolean work(Pilot pilot, List<BlockPos> targets, LocalPlayer player,
                               LookSettings look) {
        List<BlockPos> ready = new ArrayList<>();
        for (BlockPos pos : targets) {
            if (player.level().getBlockState(pos).isAir()) {
                continue;
            }
            if (BlockDistance.nearest(player, pos, player.isCrouching())
                    > look.blockReachDistance()) {
                continue;
            }
            ready.add(pos);
        }
        if (ready.isEmpty()) {
            return false;
        }
        ready.sort(Comparator.comparingDouble(
                pos -> BlockDistance.nearest(player, pos, player.isCrouching())));
        int attempts = Math.min(ATTEMPTS, ready.size());
        for (int index = 0; index < attempts; index++) {
            BlockPos target = ready.get(index);
            if (strike(pilot, player, target, look)) {
                return true;
            }
            BlockPos obstruction = obstruction(player, target, look);
            if (obstruction != null && swing(pilot, player, obstruction, look)) {
                return true;
            }
        }
        return false;
    }

    private static boolean strike(Pilot pilot, LocalPlayer player, BlockPos block,
                                  LookSettings look) {
        Aim aim = BlockReach.towards(player, block, look, false);
        if (aim == null) {
            return false;
        }
        ToolChooser.forBlock(block);
        LookController.instance().aimAt(aim, true);
        if (!onBlock(player, block, look)) {
            return false;
        }
        pilot.controls().set(Control.ATTACK, true);
        return true;
    }

    /**
     * Turns toward a block even when the ray hits something else first, then swings at
     * whatever is actually in front of the crosshair so the obstruction wears down.
     */
    private static boolean swing(Pilot pilot, LocalPlayer player, BlockPos block,
                                 LookSettings look) {
        Aim aim = BlockReach.towards(player, block, look, false);
        if (aim == null) {
            aim = BlockReach.glance(player, block);
        }
        LookController.instance().aimAt(aim, true);
        BlockHitResult hit = BlockReach.firstHit(player, aim, look.blockReachDistance(), false);
        if (hit == null) {
            return false;
        }
        BlockState state = player.level().getBlockState(hit.getBlockPos());
        if (state.isAir() || !state.getFluidState().isEmpty()
                || BlockAvoidList.contains(state.getBlock())) {
            return false;
        }
        ToolChooser.forBlock(hit.getBlockPos());
        pilot.controls().set(Control.ATTACK, true);
        return true;
    }

    private static BlockPos obstruction(LocalPlayer player, BlockPos target, LookSettings look) {
        Aim glance = BlockReach.glance(player, target);
        BlockHitResult hit = BlockReach.firstHit(player, glance, look.blockReachDistance(), false);
        if (hit == null) {
            return null;
        }
        BlockPos blocker = hit.getBlockPos();
        if (blocker.equals(target)) {
            return null;
        }
        BlockState state = player.level().getBlockState(blocker);
        if (state.isAir() || !state.getFluidState().isEmpty()
                || BlockAvoidList.contains(state.getBlock())) {
            return null;
        }
        return blocker;
    }

    private static boolean onBlock(LocalPlayer player, BlockPos block, LookSettings look) {
        Aim held = LookController.instance().effective();
        if (held == null) {
            return false;
        }
        var trace = BlockReach.trace(player, held, look, player.isCrouching());
        return trace != null
                && trace.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                && ((BlockHitResult) trace).getBlockPos().equals(block);
    }
}
