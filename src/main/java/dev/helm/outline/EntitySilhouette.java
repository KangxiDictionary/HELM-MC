package dev.helm.outline;

import net.minecraft.world.entity.Entity;

public final class EntitySilhouette {

    private EntitySilhouette() {
    }

    public static int colourOf(Entity entity) {
        if (entity == null) {
            return 0;
        }
        int attacking = AttackTargetSilhouette.colourOf(entity);
        return attacking != 0 ? attacking : ItemSilhouette.colourOf(entity);
    }
}
