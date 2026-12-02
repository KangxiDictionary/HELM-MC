package dev.helm.movement;

import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;

/**
 * Remembers the blocks HELM has placed itself, so a route does not tear its own scaffolding
 * down while the job that needed it is still running.
 *
 * <p>A scaffold is kept for a while ({@link #LIFETIME_MILLIS}) and costs extra to break while
 * any task is active. Freshly placed blocks cost more still, which keeps the pillar the player
 * just stepped onto intact. The extra cost is finite rather than absolute: when a scaffold is
 * genuinely the only way through the search can still take it, so a route can never deadlock
 * on its own bridge. When the last task ends the extra cost disappears, and blocks left behind
 * are reclaimed as ordinary terrain afterwards.</p>
 */
public final class Scaffolds {

    private static final long LIFETIME_MILLIS = 120_000L;
    private static final long FRESH_MILLIS = 15_000L;
    private static final int CAPACITY = 4096;
    private static final double BASE_PENALTY = 40.0D;
    private static final double FRESH_PENALTY = 40.0D;

    private record Placed(Block block, long at) {

    }

    private static final Map<Long, Placed> PLACED = new ConcurrentHashMap<>();
    private static final Set<String> TASKS = ConcurrentHashMap.newKeySet();

    private Scaffolds() {
    }

    public static void placed(int x, int y, int z, Block block) {
        if (block == null) {
            return;
        }
        if (PLACED.size() > CAPACITY) {
            PLACED.clear();
        }
        PLACED.put(BlockPos.asLong(x, y, z), new Placed(block, System.currentTimeMillis()));
    }

    public static void forgetAll() {
        PLACED.clear();
        TASKS.clear();
    }

    public static void begin(String task) {
        TASKS.add(task);
    }

    public static void end(String task) {
        TASKS.remove(task);
    }

    /**
     * Extra search cost for breaking a block at this position, or zero if it was not placed by
     * HELM, has been gone for long enough to count as terrain, or no task is running.
     */
    public static double breakPenalty(int x, int y, int z, Block block) {
        if (block == null || TASKS.isEmpty()) {
            return 0.0D;
        }
        Placed placed = PLACED.get(BlockPos.asLong(x, y, z));
        if (placed == null || placed.block() != block) {
            return 0.0D;
        }
        long age = System.currentTimeMillis() - placed.at();
        if (age < 0L) {
            age = 0L;
        }
        if (age >= LIFETIME_MILLIS) {
            return 0.0D;
        }
        double decay = 1.0D - (double) age / (double) LIFETIME_MILLIS;
        double penalty = BASE_PENALTY * decay;
        if (age < FRESH_MILLIS) {
            penalty += FRESH_PENALTY;
        }
        return penalty;
    }
}
