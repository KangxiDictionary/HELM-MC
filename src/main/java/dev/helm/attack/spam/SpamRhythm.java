package dev.helm.attack.spam;

import dev.helm.attack.AttackClock;
import dev.helm.attack.MobRange;
import dev.helm.attack.MobStrike;
import dev.helm.diag.Trace;
import dev.helm.follow.standing.Target;
import dev.helm.setting.AttackSettings;
import net.minecraft.client.player.LocalPlayer;

public final class SpamRhythm {

    private final AttackClock clock = new AttackClock();

    public void begin(int intervalMillis) {
        clock.wait(intervalMillis);
    }

    public void volley(Target target, LocalPlayer player, AttackSettings settings) {
        int interval = settings.intervalMillis();
        if (!clock.ready(interval)) {
            return;
        }
        if (MobStrike.throwAt(player, target.entity())) {
            Trace.instance().repeat("attack-spam", "attack", "hitting " + target.label()
                    + " every " + interval + "ms at "
                    + String.format("%.2f", MobRange.across(player, target.entity()))
                    + " blocks across");
        } else {
            Trace.instance().repeat("attack-spam-refused", "attack", "in range but the hit on "
                    + target.label() + " was refused before it was sent");
        }
    }

    public void forget() {
        clock.reset();
    }
}
