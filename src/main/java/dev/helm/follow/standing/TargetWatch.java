package dev.helm.follow.standing;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

public final class TargetWatch {

    private TargetWatch() {
    }

    public static List<Target> scan(ClientLevel level, LocalPlayer player,
                                    Predicate<Entity> wanted, TargetChoice choice) {
        List<Target> found = new ArrayList<>();
        if (level == null || player == null || wanted == null) {
            return found;
        }
        int nearest = choice.minTargetDistance();
        int nearLimit = nearest <= 0 ? 0 : nearest * nearest;
        int farLimit = choice.maxTargetDistance() <= 0
                ? Integer.MAX_VALUE
                : choice.maxTargetDistance() * choice.maxTargetDistance();
        for (Entity entity : level.entitiesForRendering()) {
            double between = player.distanceToSqr(entity);
            if (between < nearLimit || between > farLimit) {
                continue;
            }
            if (!eligible(entity, player, wanted)) {
                continue;
            }
            found.add(Target.of(entity, player.distanceTo(entity)));
        }
        return found;
    }

    public static Target sticky(List<Target> narrowed, Target held, boolean keepTarget) {
        if (!keepTarget || held == null) {
            return closest(narrowed);
        }
        for (Target target : narrowed) {
            if (target.entity() == held.entity()) {
                return held;
            }
        }
        return closest(narrowed);
    }

    public static List<Target> narrowed(List<Target> targets, Target held, TargetChoice choice) {
        List<Target> wanted = new ArrayList<>(targets);
        if (held != null && choice.ignoreSameKind()) {
            wanted.removeIf(target -> target != held && target.sameKindAs(held));
        }
        if (choice.closestOnly()) {
            Target closest = closest(wanted);
            return closest == null ? wanted : List.of(closest);
        }
        return wanted;
    }

    public static Target closest(List<Target> targets) {
        Target best = null;
        for (Target target : targets) {
            if (best == null || target.distance() < best.distance()) {
                best = target;
            }
        }
        return best;
    }

    private static boolean eligible(Entity entity, LocalPlayer player, Predicate<Entity> wanted) {
        if (entity == null || !entity.isAlive() || entity == player) {
            return false;
        }
        return wanted.test(entity);
    }
}
