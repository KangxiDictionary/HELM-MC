package dev.helm.attack.crit;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

import dev.helm.pathfinding.goal.Goal;

public record ClearGoal(Goal inside, ClientLevel level) implements Goal {

    @Override
    public boolean reached(int otherX, int otherY, int otherZ) {
        return inside.reached(otherX, otherY, otherZ)
                && ClearSpot.overHead(level, new BlockPos(otherX, otherY, otherZ));
    }

    @Override
    public double estimate(int otherX, int otherY, int otherZ) {
        return inside.estimate(otherX, otherY, otherZ);
    }

    @Override
    public String toString() {
        return "a clear spot " + inside;
    }
}
