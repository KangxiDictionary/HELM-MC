package dev.helm.tools;

import java.util.Collection;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.world.level.block.Block;

/**
 * Block types the running task wants to keep, so they are never spent as scaffolding.
 *
 * <p>Tasks register what they are after here when they start (for example the blocks a
 * {@code $mine} filter is looking for). The chooser refuses to place those blocks, and the
 * search uses the same rule to decide whether a placement is possible at all, so the two
 * never disagree about what may be spent on a bridge or a pillar.</p>
 */
public final class PlacementPolicy {

    private static final Set<Block> EXCLUDED = ConcurrentHashMap.newKeySet();

    private PlacementPolicy() {
    }

    public static void exclude(Collection<Block> blocks) {
        for (Block block : blocks) {
            if (block != null) {
                EXCLUDED.add(block);
            }
        }
    }

    public static void clear() {
        EXCLUDED.clear();
    }

    public static boolean excluded(Block block) {
        return block != null && EXCLUDED.contains(block);
    }
}
