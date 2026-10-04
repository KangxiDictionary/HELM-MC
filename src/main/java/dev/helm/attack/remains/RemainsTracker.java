package dev.helm.attack.remains;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;

import dev.helm.pathfinding.goal.AnyGoal;
import dev.helm.pathfinding.goal.DroppedGoal;
import dev.helm.pathfinding.goal.Goal;

public final class RemainsTracker {

    private static final int WINDOW = 100;
    private static final double ACROSS = 2.5D;
    private static final double ABOVE = 4.0D;

    private double siteX;
    private double siteY;
    private double siteZ;
    private String siteLabel = "";
    private int ticksLeft;
    private boolean seen;

    public void note(Entity dead, String label) {
        this.siteX = dead.getX();
        this.siteY = dead.getY();
        this.siteZ = dead.getZ();
        this.siteLabel = label;
        this.ticksLeft = WINDOW;
        this.seen = false;
    }

    public boolean pending() {
        return ticksLeft > 0;
    }

    public boolean settling() {
        return ticksLeft > 0 && !seen;
    }

    public String label() {
        return siteLabel;
    }

    public void tick() {
        if (ticksLeft > 0) {
            ticksLeft--;
        }
    }

    public void forget() {
        ticksLeft = 0;
        seen = false;
        siteLabel = "";
    }

    public Goal goal(ClientLevel level) {
        List<Goal> goals = new ArrayList<>();
        for (Entity entity : level.entitiesForRendering()) {
            if (!(entity instanceof ItemEntity dropped) || dropped.getItem().isEmpty()) {
                continue;
            }
            if (!belongedTo(dropped)) {
                continue;
            }
            seen = true;
            goals.add(new DroppedGoal(where(dropped)));
        }
        if (goals.isEmpty()) {
            return null;
        }
        return goals.size() == 1 ? goals.getFirst() : AnyGoal.of(goals);
    }

    private boolean belongedTo(ItemEntity dropped) {
        double along = dropped.getX() - siteX;
        double over = dropped.getZ() - siteZ;
        double up = dropped.getY() - siteY;
        return along * along + over * over <= ACROSS * ACROSS && Math.abs(up) <= ABOVE;
    }

    private static BlockPos where(ItemEntity dropped) {
        return BlockPos.containing(dropped.getX(), dropped.getY() + 0.1D, dropped.getZ());
    }
}
