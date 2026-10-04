package dev.helm.outline;

import net.minecraft.util.ARGB;
import net.minecraft.world.entity.Entity;

import dev.helm.attack.AttackTask;
import dev.helm.setting.OutlineSettings;
import dev.helm.setting.Settings;

public final class AttackTargetSilhouette {

    private AttackTargetSilhouette() {
    }

    public static int colourOf(Entity entity) {
        if (entity == null || !Settings.holder().attack().renderTarget()) {
            return 0;
        }
        if (entity != AttackTask.instance().target()) {
            return 0;
        }
        OutlineSettings settings = Settings.holder().outline();
        return settings.enabled() ? ARGB.opaque(settings.attackColour()) : 0;
    }
}
