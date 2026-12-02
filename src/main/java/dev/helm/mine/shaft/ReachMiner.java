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
import dev.helm.diag.Trace;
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
 *
 * <p>The swing is sent whenever the ray toward the target lands on anything solid, not only
 * when it lands exactly on the target. The head catches up a tick or two behind the aim, and
 * waiting for a perfect hit meant standing still with nothing happening; swinging at the face
 * in front always makes progress.</p>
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
            if (obstruction != null && strike(pilot, player, obstruction, look)) {
                return true;
            }
        }
        Trace.instance().repeat("mine-stuck", "mine", "in reach but no swing lands, target "
                + ready.get(0).getX() + " " + ready.get(0).getY() + " " + ready.get(0).getZ()
                + " at " + (int) BlockDistance.nearest(player, ready.get(0),
                        player.isCrouching()) + " blocks");
        return false;
    }

    private static boolean strike(Pilot pilot, LocalPlayer player, BlockPos block,
                                  LookSettings look) {
        Aim aim = BlockReach.towards(player, block, look, false);
        if (aim == null) {
            aim = BlockReach.glance(player, block);
        }
        LookController.instance().aimAt(aim, true);
        return swing(pilot, player, aim, look);
    }

    /**
     * Swings at whatever solid block the ray meets, preferring the aimed face. This is what
     * makes the miner keep working while the rotation is still catching up.
     */
    private static boolean swing(Pilot pilot, LocalPlayer player, Aim aim, LookSettings look) {
        BlockHitResult hit = BlockReach.firstHit(player, aim, look.blockReachDistance(), false);
        if (hit == null) {
            return false;
        }
        BlockPos at = hit.getBlockPos();
        BlockState state = player.level().getBlockState(at);
        if (state.isAir() || !state.getFluidState().isEmpty()
                || BlockAvoidList.contains(state.getBlock())) {
            return false;
        }
        ToolChooser.forBlock(at);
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
}
