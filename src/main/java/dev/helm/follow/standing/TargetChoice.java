package dev.helm.follow.standing;

public interface TargetChoice {

    int minTargetDistance();

    int maxTargetDistance();

    boolean keepTarget();

    boolean closestOnly();

    boolean ignoreSameKind();
}
