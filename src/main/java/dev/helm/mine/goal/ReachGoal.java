package dev.helm.mine.goal;

import dev.helm.pathfinding.goal.Goal;

/**
 * Anywhere the player can stand and still hit the block.
 *
 * <p>Standing spots for a wanted block used to be diagrammed by hand: directly below it,
 * directly above it, or in its own column. A block hanging in the air fits none of those
 * once the vein below it is gone, and asking for a spot in mid air is a route that can never
 * be walked. This goal instead accepts any standpoint within reach of the block, in any
 * direction, which is what a player does with a log stuck in a canopy: find a branch, a
 * leaf or a ledge within arm's length and swing from there.</p>
 *
 * <p>No line of sight is required here on purpose. The miner breaks the first block in the
 * way when it arrives, so a target behind leaves or stone is still worth walking to.</p>
 */
public final class ReachGoal implements Goal {

    private static final double REACH = 4.5D;
    private static final double EYE_HEIGHT = 1.62D;

    private final int x;
    private final int y;
    private final int z;

    public ReachGoal(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean reached(int otherX, int otherY, int otherZ) {
        return distanceSq(otherX, otherY, otherZ) <= REACH * REACH;
    }

    @Override
    public double estimate(int otherX, int otherY, int otherZ) {
        return Math.max(0.0D, Math.sqrt(distanceSq(otherX, otherY, otherZ)) - REACH);
    }

    private double distanceSq(int otherX, int otherY, int otherZ) {
        double dx = (otherX + 0.5D) - (x + 0.5D);
        double dy = otherY + EYE_HEIGHT - (y + 0.5D);
        double dz = (otherZ + 0.5D) - (z + 0.5D);
        return dx * dx + dy * dy + dz * dz;
    }
}
