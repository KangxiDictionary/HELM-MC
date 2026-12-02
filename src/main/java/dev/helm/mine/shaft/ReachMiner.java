package dev.helm.mine.shaft;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import dev.helm.aim.Aim;
import dev.helm.aim.BlockDistance;
import dev.helm.aim.BlockReach;
import dev.helm.aim.LookController;
import dev.helm.control.Control;
import dev.helm.diag.Trace;
import dev.helm.navigate.Pilot;
import dev.helm.setting.LookSettings;
import dev.helm.tools.BlockAvoidList;
import dev.helm.tools.ToolChooser;

/**
 * Mines a wanted block that is already within reach, without walking to it.
 *
 * <p>Only blocks the crosshair can actually land on are struck. The earlier version swung at
 * whatever solid block the ray toward a target met first, which turned into digging the grass,
 * leaves and stone around the player while never finishing the target and never letting the
 * route continue - the player stood still and the view swung about. Leaves are the one
 * exception: when the player is standing still they are cleared to uncover a log behind them,
 * because that is what the canopy of a tree looks like from the ground.</p>
 */
public final class ReachMiner {

    private static final int ATTEMPTS = 4;

    private ReachMiner() {
    }

    public static boolean work(Pilot pilot, List<BlockPos> targets, LocalPlayer player,
                               LookSettings look, boolean clearLeaves) {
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
            if (strikeTarget(pilot, player, target, look)) {
                return true;
            }
            if (!clearLeaves) {
                continue;
            }
            BlockPos leaves = leavesInTheWay(player, target, look);
            if (leaves != null && strikeTarget(pilot, player, leaves, look)) {
                return true;
            }
        }
        Trace.instance().repeat("mine-stuck", "mine", "in reach but not hittable, nearest "
                + ready.get(0).getX() + " " + ready.get(0).getY() + " " + ready.get(0).getZ()
                + " at " + (int) BlockDistance.nearest(player, ready.get(0),
                        player.isCrouching()) + " blocks");
        return false;
    }

    /**
     * Aims at the block and does not swing until the crosshair actually rests on it. The
     * player keeps standing while the head turns, which is what stops the old behaviour of
     * swinging at whatever happened to be under the crosshair during the turn.
     */
    private static boolean strikeTarget(Pilot pilot, LocalPlayer player, BlockPos block,
                                        LookSettings look) {
        Aim aim = BlockReach.towards(player, block, look, false);
        if (aim == null) {
            return false;
        }
        ToolChooser.forBlock(block);
        LookController.instance().aimAt(aim, true);
        if (!crosshairOn(player, block, look)) {
            return true;
        }
        pilot.controls().set(Control.ATTACK, true);
        return true;
    }

    private static boolean crosshairOn(LocalPlayer player, BlockPos block, LookSettings look) {
        Aim held = LookController.instance().effective();
        if (held == null) {
            return false;
        }
        BlockHitResult hit = BlockReach.firstHit(player, held, look.blockReachDistance(), false);
        return hit != null && hit.getBlockPos().equals(block);
    }

    private static BlockPos leavesInTheWay(LocalPlayer player, BlockPos target,
                                           LookSettings look) {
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
        if (!state.is(BlockTags.LEAVES) && state.getBlock() != Blocks.VINE
                && state.getBlock() != Blocks.GLOW_LICHEN) {
            return null;
        }
        Aim aim = BlockReach.towards(player, blocker, look, false);
        if (aim == null) {
            return null;
        }
        ToolChooser.forBlock(blocker);
        LookController.instance().aimAt(aim, true);
        BlockHitResult leaves = BlockReach.firstHit(player, aim, look.blockReachDistance(), false);
        return leaves != null && leaves.getBlockPos().equals(blocker) ? blocker : null;
    }
}
