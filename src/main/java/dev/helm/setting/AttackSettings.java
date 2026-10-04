package dev.helm.setting;

import dev.helm.follow.standing.StandingRules;
import dev.helm.follow.standing.TargetChoice;

public final class AttackSettings extends SettingSection implements TargetChoice, StandingRules {

    public static final String MODE = "attack.mode";
    public static final String INTERVAL_MILLIS = "attack.intervalMillis";
    public static final String START_DISTANCE = "attack.startDistance";
    public static final String HIT_DISTANCE = "attack.hitDistance";
    public static final String CRIT_FALL_DROP = "attack.critFallDrop";
    public static final String RADIUS = "attack.radius";
    public static final String VERTICAL_RADIUS = "attack.verticalRadius";
    public static final String OFFSET_DISTANCE = "attack.offsetDistance";
    public static final String OFFSET_DIRECTION = "attack.offsetDirection";
    public static final String VERTICAL_OFFSET = "attack.verticalOffset";
    public static final String MAX_TARGET_DISTANCE = "attack.maxTargetDistance";
    public static final String MIN_TARGET_DISTANCE = "attack.minTargetDistance";
    public static final String WAIT_TICKS = "attack.waitTicks";
    public static final String RETRY_TICKS = "attack.retryTicks";
    public static final String REPLAN_TICKS = "attack.replanTicks";
    public static final String HOLD_WHEN_CLOSE = "attack.holdWhenClose";
    public static final String SPRINT = "attack.sprint";
    public static final String BREAK_BLOCKS = "attack.breakBlocks";
    public static final String PLACE_BLOCKS = "attack.placeBlocks";
    public static final String KEEP_TARGET = "attack.keepTarget";
    public static final String CLOSEST_ONLY = "attack.closestOnly";
    public static final String IGNORE_SAME_KIND = "attack.ignoreSameKind";
    public static final String LOOK_AT_TARGET = "attack.lookAtTarget";
    public static final String LOOK_DISTANCE = "attack.lookDistance";
    public static final String AUTO_WEAPON = "attack.autoWeapon";
    public static final String RENDER_TARGET = "attack.renderTarget";
    public static final String COLLECT_REMAINS = "attack.collectRemains";
    public static final String MAX_LOOK_PITCH = "attack.maxLookPitch";

    public AttackSettings() {
        text(MODE, "Attack mode",
                "How the mob is hit. Spam throws repeated hits at it. Crit jumps at it and "
                        + "hits once part way down, which needs the player not to be "
                        + "sprinting or in water.", AttackMode.SPAM.written())
                .offering(AttackMode.words());
        count(INTERVAL_MILLIS, "Attack interval millis",
                "How many milliseconds between hits in spam mode. Two hundred is five hits a "
                        + "second, which is quick enough to stay at full attack strength.",
                200, 20, 2000);
        amount(START_DISTANCE, "Attack start distance",
                "How close the mob must be before HELM stops walking and starts hitting, "
                        + "measured horizontally, so being above or below it does not count "
                        + "against you. Lowering it makes HELM fight from further out.",
                1.5D, 0.5D, 8.0D);
        amount(HIT_DISTANCE, "Attack hit distance",
                "The furthest a hit is thrown from, measured horizontally, so a mob below or "
                        + "above HELM on a ledge still counts as close. Deliberately wider than "
                        + "the start distance, so a mob that shifts about while HELM stands next "
                        + "to it keeps being hit.", 2.5D, 0.5D, 8.0D);
        amount(CRIT_FALL_DROP, "Crit fall drop",
                "How many blocks below the point you left the ground the hit lands, so the hit "
                        + "is thrown part way down rather than the instant you start to fall.",
                0.6D, 0.0D, 4.0D);
        count(RADIUS, "Attack radius",
                "How many blocks across from the spot count as close enough. Zero means HELM "
                        + "has to stand on the exact column.", 3, 0, 32);
        count(VERTICAL_RADIUS, "Attack vertical radius",
                "How many blocks up or down from the spot count as close enough. Zero means "
                        + "only the mob's own level.", 2, 0, 32);
        amount(OFFSET_DISTANCE, "Attack offset distance",
                "Stand this many blocks away from the mob instead of on it. Zero walks onto the "
                        + "mob's own block.", 0.0D, 0.0D, 64.0D);
        amount(OFFSET_DIRECTION, "Attack offset direction",
                "Which side of the mob the offset sits on, in degrees. Zero is south, ninety is "
                        + "west.", 0.0D, -360.0D, 360.0D);
        amount(VERTICAL_OFFSET, "Attack vertical offset",
                "How many blocks up or down from the mob the spot sits. Negative is below, so a "
                        + "negative value stands under a flying mob.", 0.0D, -32.0D, 32.0D);
        count(MAX_TARGET_DISTANCE, "Attack target max distance",
                "Ignore any mob further away than this many blocks. Zero has no limit.", 0, 0, 512);
        count(MIN_TARGET_DISTANCE, "Attack target min distance",
                "Ignore any mob nearer than this many blocks, so a mob that has walked into you "
                        + "is no longer a target. Zero has no minimum.", 0, 0, 64);
        count(WAIT_TICKS, "Attack wait ticks",
                "How long to keep waiting when nothing matches, in case the mob has only stepped "
                        + "out of sight. Zero gives up at once.", 20, 0, 600);
        count(RETRY_TICKS, "Attack retry ticks",
                "How long to wait before searching again after no path could be found.", 20, 0, 600);
        count(REPLAN_TICKS, "Attack replan ticks",
                "How long to wait after the mob moves before searching again. Zero reacts on the "
                        + "very next tick.", 2, 0, 200);
        flag(HOLD_WHEN_CLOSE, "Hold when close",
                "Stand still once close enough instead of taking another step towards a mob that "
                        + "is already inside the radius.", true);
        flag(SPRINT, "Attack sprint",
                "Allow sprinting on the way to the mob. Crits need it off at the moment of the "
                        + "hit, which HELM handles by standing still before jumping.", true);
        flag(BREAK_BLOCKS, "Attack break blocks",
                "Allow breaking blocks that stand between you and the mob.", true);
        flag(PLACE_BLOCKS, "Attack place blocks",
                "Allow placing blocks to bridge a gap on the way to the mob.", true);
        flag(KEEP_TARGET, "Attack keep target",
                "Stay on the mob already being attacked instead of switching to a closer one, so "
                        + "a crowd does not pull the attack about.", false);
        flag(CLOSEST_ONLY, "Attack closest only",
                "Work towards the single closest match instead of every match at once.", false);
        flag(IGNORE_SAME_KIND, "Attack ignore same kind",
                "Skip a closer match of the same kind as the one already being attacked, so a "
                        + "crowd does not pull the attack between them.", false);
        flag(LOOK_AT_TARGET, "Attack look at target",
                "Turn your own view onto the mob once it is close. The body still faces the "
                        + "direction HELM is walking, so the server is never told to look at "
                        + "anything.", true);
        amount(LOOK_DISTANCE, "Attack look distance",
                "How far the mob may be before HELM turns your view onto it, measured "
                        + "horizontally. Zero is as soon as it is picked up at all.", 6.0D,
                0.0D, 32.0D);
        flag(AUTO_WEAPON, "Attack auto weapon",
                "Hold the best weapon for hitting, preferring a sword over an axe, and pick one "
                        + "up from the inventory when none is held.", true);
        flag(RENDER_TARGET, "Attack render target",
                "Draw a glowing outline around the mob HELM is currently hitting.", true);
        flag(COLLECT_REMAINS, "Attack collect remains",
                "Walk over what a killed mob dropped and pick it up before moving on to the "
                        + "next one. Turning it off goes straight back to fighting.", true);
        amount(MAX_LOOK_PITCH, "Attack max look pitch",
                "How far up or down the camera may tilt while watching, in degrees.", 80.0D,
                0.0D, 90.0D);
    }

    public AttackMode mode() {
        return AttackMode.read(words(MODE));
    }

    public int intervalMillis() {
        return level(INTERVAL_MILLIS);
    }

    public double startDistance() {
        return rate(START_DISTANCE);
    }

    public double hitDistance() {
        return rate(HIT_DISTANCE);
    }

    public double critFallDrop() {
        return rate(CRIT_FALL_DROP);
    }

    @Override
    public int radius() {
        return level(RADIUS);
    }

    @Override
    public int verticalRadius() {
        return level(VERTICAL_RADIUS);
    }

    @Override
    public double offsetDistance() {
        return rate(OFFSET_DISTANCE);
    }

    @Override
    public double offsetDirection() {
        return rate(OFFSET_DIRECTION);
    }

    @Override
    public double verticalOffset() {
        return rate(VERTICAL_OFFSET);
    }

    @Override
    public int maxTargetDistance() {
        return level(MAX_TARGET_DISTANCE);
    }

    @Override
    public int minTargetDistance() {
        return level(MIN_TARGET_DISTANCE);
    }

    @Override
    public boolean keepTarget() {
        return on(KEEP_TARGET);
    }

    @Override
    public boolean closestOnly() {
        return on(CLOSEST_ONLY);
    }

    @Override
    public boolean ignoreSameKind() {
        return on(IGNORE_SAME_KIND);
    }

    public int waitTicks() {
        return level(WAIT_TICKS);
    }

    public int retryTicks() {
        return level(RETRY_TICKS);
    }

    public int replanTicks() {
        return level(REPLAN_TICKS);
    }

    public boolean holdWhenClose() {
        return on(HOLD_WHEN_CLOSE);
    }

    public boolean sprint() {
        return on(SPRINT);
    }

    public boolean breakBlocks() {
        return on(BREAK_BLOCKS);
    }

    public boolean placeBlocks() {
        return on(PLACE_BLOCKS);
    }

    public boolean lookAtTarget() {
        return on(LOOK_AT_TARGET);
    }

    public double lookDistance() {
        return rate(LOOK_DISTANCE);
    }

    public boolean autoWeapon() {
        return on(AUTO_WEAPON);
    }

    public boolean renderTarget() {
        return on(RENDER_TARGET);
    }

    public boolean collectRemains() {
        return on(COLLECT_REMAINS);
    }

    public double maxLookPitch() {
        return rate(MAX_LOOK_PITCH);
    }
}
