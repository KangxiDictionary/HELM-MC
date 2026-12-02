package dev.helm.mine.goal;

import dev.helm.pathfinding.goal.Goal;
import dev.helm.pathfinding.goal.GoalDistances;

/**
 * Stand in the target's column, within reach below it.
 *
 * <p>This is what a player does with a block high in a tree: walk to the trunk, stand at the
 * bottom and mine upwards. Asking for a spot directly under the target instead asks for mid
 * air whenever the vein below it has already been mined out, which no route can reach without
 * pillaring. Standing any further below is no use either, so the column is only accepted
 * inside overhead reach of the target.</p>
 */
public final class ColumnBelowGoal implements Goal {

    private static final int REACH = 4;

    private final int x;
    private final int y;
    private final int z;

    public ColumnBelowGoal(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public boolean reached(int otherX, int otherY, int otherZ) {
        return otherX == x && otherZ == z && otherY <= y && y - otherY <= REACH;
    }

    @Override
    public double estimate(int otherX, int otherY, int otherZ) {
        double vertical = Math.max(0, y - REACH - otherY);
        return GoalDistances.flat(otherX - x, otherZ - z) + vertical;
    }
}
