package dev.helm.mine.goal;

import dev.helm.pathfinding.goal.Goal;
import dev.helm.pathfinding.world.BlockView;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Anywhere the player can stand, see the block, and hit it.
 *
 * <p>Line of sight is part of the test on purpose. Without it the goal is satisfied from
 * anywhere within arm's length, including a spot where leaves or stone sit between the eye
 * and the block; the miner then had to clear whatever was in the way. Requiring a clear look
 * makes walking to a better angle the way a blocked block is dealt with, which is what a
 * player does, and keeps the clear-the-canopy path for the overhead miner only.</p>
 */
public final class ReachGoal implements Goal {

    private static final double REACH = 4.5D;
    private static final double EYE_HEIGHT = 1.62D;
    private static final double STEP = 0.25D;

    private final BlockView world;
    private final int x;
    private final int y;
    private final int z;

    public ReachGoal(BlockView world, int x, int y, int z) {
        this.world = world;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean reached(int otherX, int otherY, int otherZ) {
        double dx = (otherX + 0.5D) - (x + 0.5D);
        double dy = otherY + EYE_HEIGHT - (y + 0.5D);
        double dz = (otherZ + 0.5D) - (z + 0.5D);
        if (dx * dx + dy * dy + dz * dz > REACH * REACH) {
            return false;
        }
        return clearLook(otherX + 0.5D, otherY + EYE_HEIGHT, otherZ + 0.5D);
    }

    @Override
    public double estimate(int otherX, int otherY, int otherZ) {
        double dx = (otherX + 0.5D) - (x + 0.5D);
        double dy = otherY + EYE_HEIGHT - (y + 0.5D);
        double dz = (otherZ + 0.5D) - (z + 0.5D);
        return Math.max(0.0D, Math.sqrt(dx * dx + dy * dy + dz * dz) - REACH);
    }

    private boolean clearLook(double eyeX, double eyeY, double eyeZ) {
        double dx = (x + 0.5D) - eyeX;
        double dy = (y + 0.5D) - eyeY;
        double dz = (z + 0.5D) - eyeZ;
        double length = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (length < STEP) {
            return true;
        }
        double stepX = dx / length * STEP;
        double stepY = dy / length * STEP;
        double stepZ = dz / length * STEP;
        double atX = eyeX;
        double atY = eyeY;
        double atZ = eyeZ;
        for (double travelled = 0; travelled < length - STEP; travelled += STEP) {
            atX += stepX;
            atY += stepY;
            atZ += stepZ;
            BlockPos pos = BlockPos.containing(atX, atY, atZ);
            if (pos.getX() == x && pos.getY() == y && pos.getZ() == z) {
                return true;
            }
            BlockState state = world.stateAt(pos.getX(), pos.getY(), pos.getZ());
            if (state.isAir() || state.canBeReplaced()) {
                continue;
            }
            return false;
        }
        return true;
    }
}
