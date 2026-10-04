package dev.helm.attack.crit;

import dev.helm.attack.AttackClock;
import dev.helm.attack.MobRange;
import dev.helm.attack.MobStrike;
import dev.helm.diag.Trace;
import dev.helm.follow.standing.Target;
import dev.helm.setting.AttackSettings;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;

public final class CritHop {

    private static final double DESCENDING = -0.0001D;
    private static final int BLOCKED_TICKS = 10;

    private final AttackClock clock = new AttackClock();

    private CritPhase phase = CritPhase.STANDING;
    private double highest;
    private int waiting;

    public void hop(Target target, LocalPlayer player, ClientLevel level,
                    AttackSettings settings) {
        double reach = settings.hitDistance();
        if (player.onGround()) {
            grounded(target, player, level, settings, reach);
            return;
        }
        airborne(target, player, settings, reach);
    }

    public void forget() {
        phase = CritPhase.STANDING;
        highest = 0.0D;
        waiting = 0;
        clock.reset();
    }

    private void grounded(Target target, LocalPlayer player, ClientLevel level,
                          AttackSettings settings, double reach) {
        if (phase == CritPhase.HOPPING) {
            if (++waiting <= BLOCKED_TICKS) {
                return;
            }
            blocked(target);
            return;
        }
        waiting = 0;
        highest = player.getY();
        if (MobRange.across(player, target.entity()) > reach) {
            return;
        }
        if (!ClearSpot.overHead(level, player.blockPosition())) {
            Trace.instance().pulse("attack-crit-no-room", "attack", "there is no room above "
                    + target.label() + " to jump, so no crit is thrown until there is");
            return;
        }
        int interval = settings.intervalMillis();
        if (!clock.ready(interval)) {
            return;
        }
        phase = CritPhase.HOPPING;
        player.jumpFromGround();
        Trace.instance().event("attack", "took off at " + target.label() + " from "
                + String.format("%.2f", MobRange.across(player, target.entity()))
                + " blocks across");
    }

    private void blocked(Target target) {
        Trace.instance().event("attack", "the jump at " + target.label() + " never left the "
                + "ground in " + BLOCKED_TICKS + " ticks, so it is trying again");
        phase = CritPhase.STANDING;
        waiting = 0;
    }

    private void airborne(Target target, LocalPlayer player, AttackSettings settings,
                          double reach) {
        if (phase != CritPhase.HOPPING) {
            return;
        }
        highest = Math.max(highest, player.getY());
        if (player.getDeltaMovement().y >= DESCENDING) {
            return;
        }
        double fallen = highest - player.getY();
        if (fallen < settings.critFallDrop()) {
            return;
        }
        phase = CritPhase.SPENT;
        double across = MobRange.across(player, target.entity());
        if (across > reach) {
            Trace.instance().pulse("attack-crit-drift", "attack", "the mob was " + String.format(
                    "%.2f", across) + " blocks across when the hit came due, past the "
                    + String.format("%.2f", reach) + " reach, so it was not thrown");
            return;
        }
        if (MobStrike.throwAt(player, target.entity())) {
            Trace.instance().repeat("attack-crit", "attack", "hit " + target.label()
                    + " after falling " + String.format("%.2f", fallen) + " blocks from the top "
                    + "of the jump, " + String.format("%.2f", across)
                    + " blocks across, closing at "
                    + String.format("%.2f", player.getDeltaMovement().y));
        } else {
            Trace.instance().pulse("attack-crit-refused", "attack", "the hit on " + target.label()
                    + " was refused before it was sent");
        }
    }
}