package dev.helm.attack.crit;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;

import dev.helm.follow.standing.StandingSpot;

public final class ClearSpot {

    private static final int CLEARANCE = 3;
    private static final int SEARCH = 2;

    private ClearSpot() {
    }

    public static StandingSpot near(StandingSpot wanted, ClientLevel level) {
        if (clear(level, wanted.x(), wanted.y(), wanted.z())) {
            return wanted;
        }
        for (int ring = 1; ring <= SEARCH; ring++) {
            for (int along = -ring; along <= ring; along++) {
                for (int over = -ring; over <= ring; over++) {
                    if (Math.abs(along) != ring && Math.abs(over) != ring) {
                        continue;
                    }
                    int x = wanted.x() + along;
                    int z = wanted.z() + over;
                    if (clear(level, x, wanted.y(), z)) {
                        return new StandingSpot(x, wanted.y(), z);
                    }
                }
            }
        }
        return null;
    }

    public static boolean overHead(ClientLevel level, BlockPos feet) {
        return clear(level, feet.getX(), feet.getY(), feet.getZ());
    }

    private static boolean clear(ClientLevel level, int x, int y, int z) {
        for (int up = 1; up <= CLEARANCE; up++) {
            if (!level.getBlockState(new BlockPos(x, y + up, z)).isAir()) {
                return false;
            }
        }
        return true;
    }
}
