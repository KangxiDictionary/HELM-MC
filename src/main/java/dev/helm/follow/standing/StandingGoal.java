package dev.helm.follow.standing;

import java.util.ArrayList;
import java.util.List;

import dev.helm.pathfinding.goal.AnyGoal;
import dev.helm.pathfinding.goal.Goal;
import dev.helm.pathfinding.goal.NearGoal;

public record StandingGoal(Target target, StandingSpot spot, Goal goal) {

    public static StandingGoal towards(List<Target> targets, StandingRules rules) {
        Target closest = TargetWatch.closest(targets);
        List<Goal> spots = new ArrayList<>(targets.size());
        for (Target target : targets) {
            spots.add(goalOn(target, rules));
        }
        Goal goal = spots.size() == 1 ? spots.getFirst() : AnyGoal.of(spots);
        return new StandingGoal(closest, spotOn(closest, rules), goal);
    }

    public boolean reached(int feetX, int feetY, int feetZ) {
        return goal.reached(feetX, feetY, feetZ);
    }

    private static NearGoal goalOn(Target target, StandingRules rules) {
        StandingSpot where = spotOn(target, rules);
        return new NearGoal(where.x(), where.y(), where.z(), rules.radius(),
                rules.verticalRadius());
    }

    private static StandingSpot spotOn(Target target, StandingRules rules) {
        return OffsetBearing.behind(target, rules.offsetDirection(),
                rules.offsetDistance(), rules.verticalOffset());
    }
}
