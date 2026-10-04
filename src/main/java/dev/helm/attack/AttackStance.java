package dev.helm.attack;

import dev.helm.follow.standing.StandingRules;
import dev.helm.setting.AttackSettings;

public record AttackStance(AttackSettings settings) implements StandingRules {

    public static AttackStance of(AttackSettings settings) {
        return new AttackStance(settings);
    }

    @Override
    public int radius() {
        return Math.max(1, Math.min(settings.radius(), reachable()));
    }

    private int reachable() {
        return (int) Math.floor(settings.hitDistance());
    }

    @Override
    public int verticalRadius() {
        return settings.verticalRadius();
    }

    @Override
    public double offsetDistance() {
        return settings.offsetDistance();
    }

    @Override
    public double offsetDirection() {
        return settings.offsetDirection();
    }

    @Override
    public double verticalOffset() {
        return settings.verticalOffset();
    }
}
