package dev.helm.attack;

import java.util.List;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;

import dev.helm.aim.Aim;
import dev.helm.aim.Aiming;
import dev.helm.aim.LookController;
import dev.helm.attack.crit.ClearGoal;
import dev.helm.attack.crit.ClearSpot;
import dev.helm.attack.crit.CritHop;
import dev.helm.attack.mob.MobSubject;
import dev.helm.attack.remains.RemainsTracker;
import dev.helm.attack.spam.SpamRhythm;
import dev.helm.diag.Trace;
import dev.helm.farm.FarmTask;
import dev.helm.follow.FollowTask;
import dev.helm.follow.standing.StandingGoal;
import dev.helm.follow.standing.StandingSpot;
import dev.helm.follow.standing.Target;
import dev.helm.follow.standing.TargetWatch;
import dev.helm.mine.MineTask;
import dev.helm.navigate.NavigatorAgent;
import dev.helm.navigate.Objective;
import dev.helm.navigate.Pilot;
import dev.helm.pathfinding.goal.Goal;
import dev.helm.pathfinding.search.SearchJob;
import dev.helm.setting.AttackMode;
import dev.helm.setting.AttackSettings;
import dev.helm.setting.ClientNotice;
import dev.helm.setting.Settings;

public final class AttackTask {

    private static final AttackTask INSTANCE = new AttackTask();

    private static final double SHOULDER = 0.85D;

    private final SpamRhythm spam = new SpamRhythm();
    private final CritHop crit = new CritHop();
    private final RemainsTracker remains = new RemainsTracker();

    private boolean installed;
    private MobSubject subject;
    private Target held;
    private int waiting;
    private int retry;
    private int replan;

    private AttackTask() {
    }

    public static AttackTask instance() {
        return INSTANCE;
    }

    public void install() {
        if (installed) {
            return;
        }
        installed = true;
        ClientTickEvents.END_CLIENT_TICK.register(client -> INSTANCE.onTick());
    }

    public boolean running() {
        return subject != null;
    }

    public void start(MobSubject wanted) {
        MineTask.instance().stop();
        FarmTask.instance().stop();
        FollowTask.instance().stop();
        NavigatorAgent.instance().pilot().forgetObjective();
        subject = wanted;
        held = null;
        waiting = 0;
        retry = 0;
        replan = 0;
        crit.forget();
        remains.forget();
        AttackSettings settings = Settings.holder().attack();
        spam.begin(settings.intervalMillis());
        Trace.instance().barrier("attack");
        Trace.instance().event("attack", "attacking " + wanted.describe() + " in "
                + settings.mode().written() + " mode");
    }

    public void stop() {
        subject = null;
        held = null;
        waiting = 0;
        retry = 0;
        replan = 0;
        crit.forget();
        spam.forget();
        remains.forget();
        Pilot pilot = NavigatorAgent.instance().pilot();
        pilot.halt();
        pilot.forgetObjective();
        LookController.instance().clear();
    }

    public void onTick() {
        MobSubject wanted = subject;
        if (wanted == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        LocalPlayer player = client.player;
        ClientLevel level = client.level;
        if (player == null || level == null || !NavigatorAgent.instance().navigator().ready()) {
            return;
        }
        AttackSettings settings = Settings.holder().attack();
        AttackMode mode = settings.mode();
        noticeFallen(settings);
        if (remains.pending()) {
            if (settings.collectRemains()) {
                gather(level, player, settings);
                return;
            }
            remains.forget();
        }
        List<Target> targets = TargetWatch.scan(level, player, wanted::matches, settings);
        if (targets.isEmpty()) {
            nothingMatched(wanted, settings);
            return;
        }
        waiting = 0;

        held = TargetWatch.sticky(TargetWatch.narrowed(targets, held, settings), held,
                settings.keepTarget());
        List<Target> chosen = held == null ? targets : List.of(held);
        StandingGoal standing = StandingGoal.towards(chosen, AttackStance.of(settings));
        StandingSpot clear = mode == AttackMode.CRIT
                ? ClearSpot.near(standing.spot(), level)
                : null;
        boolean needsRoom = clear != null;
        if (needsRoom) {
            standing = new StandingGoal(standing.target(), clear,
                    new ClearGoal(standing.goal(), level));
        } else if (mode == AttackMode.CRIT) {
            Trace.instance().pulse("attack-crit-no-room", "attack", "nothing within two blocks "
                    + "of " + standing.target().label() + " has room to jump, so HELM fights "
                    + "without criting");
        }
        Trace.instance().pulse("attack-target", "attack", "attacking "
                + standing.target().label() + " from " + standing.spot().label()
                + ", " + targets.size() + " in range");

        if (inMelee(standing.target(), player, level, settings, needsRoom)) {
            arrived(settings);
        } else {
            closeGap(standing, player, settings);
        }
        if (settings.autoWeapon()) {
            WeaponChooser.holdBest(player);
        }
        swing(standing.target(), player, level, settings, mode);
        watch(standing.target(), player, settings);
    }

    public Entity target() {
        return held == null ? null : held.entity();
    }

    private void noticeFallen(AttackSettings settings) {
        if (held == null || held.entity().isAlive()) {
            return;
        }
        String label = held.label();
        if (settings.collectRemains()) {
            remains.note(held.entity(), label);
            Trace.instance().event("attack", label + " died, so whatever it dropped will be "
                    + "picked up before the next one is fought");
        }
        held = null;
    }

    private void gather(ClientLevel level, LocalPlayer player, AttackSettings settings) {
        remains.tick();
        Goal goal = remains.goal(level);
        if (goal == null) {
            if (remains.settling()) {
                Trace.instance().pulse("attack-remains-wait", "attack", "waiting for "
                        + remains.label() + " to drop anything");
                return;
            }
            Trace.instance().event("attack", "everything " + remains.label()
                    + " dropped is collected, so the next one is next");
            remains.forget();
            return;
        }
        if (goal.reached(player.getBlockX(), player.getBlockY(), player.getBlockZ())) {
            arrived(settings);
            Trace.instance().pulse("attack-remains", "attack", "standing on what "
                    + remains.label() + " dropped, waiting for it to be picked up");
            return;
        }
        walkTo(goal, "what " + remains.label() + " dropped", player, settings);
    }

    private boolean inMelee(Target target, LocalPlayer player, ClientLevel level,
                            AttackSettings settings, boolean needsRoom) {
        if (!within(target, player, settings.startDistance())) {
            return false;
        }
        return !needsRoom || ClearSpot.overHead(level, player.blockPosition());
    }

    private static boolean within(Target target, LocalPlayer player, double limit) {
        return MobRange.across(player, target.entity()) <= limit;
    }

    private void nothingMatched(MobSubject wanted, AttackSettings settings) {
        waiting++;
        held = null;
        crit.forget();
        if (waiting <= settings.waitTicks()) {
            Trace.instance().pulse("attack-waiting", "attack", "nothing matches "
                    + wanted.describe() + " yet, waiting tick " + waiting
                    + " of " + settings.waitTicks());
            return;
        }
        Trace.instance().event("attack", "nothing matched " + wanted.describe()
                + " for " + waiting + " ticks, so it is giving up");
        ClientNotice.warn("Nothing left to attack.");
        stop();
    }

    private void arrived(AttackSettings settings) {
        retry = 0;
        replan = 0;
        if (!settings.holdWhenClose()) {
            return;
        }
        Pilot pilot = NavigatorAgent.instance().pilot();
        if (pilot.isWalking() || pilot.searching()) {
            Trace.instance().event("attack", "close enough, so the walk is stopped");
            pilot.halt();
            pilot.forgetObjective();
        }
        pilot.holdStill();
    }

    private void closeGap(StandingGoal standing, LocalPlayer player, AttackSettings settings) {
        walkTo(standing.goal(), "a way to " + standing.spot().label()
                + " to reach " + standing.target().label(), player, settings);
    }

    private void walkTo(Goal goal, String what, LocalPlayer player, AttackSettings settings) {
        Pilot pilot = NavigatorAgent.instance().pilot();
        if (walkStillCounts(pilot, goal)) {
            replan = 0;
            return;
        }
        if (pilot.searching()) {
            return;
        }
        if (replan > 0) {
            replan--;
            return;
        }
        if (pilot.unreachable() && retry > 0) {
            retry--;
            Trace.instance().pulse("attack-blocked", "attack", "nothing walkable reaches "
                    + what + " yet, looking again in " + retry + " ticks");
            return;
        }
        if (pilot.unreachable()) {
            Trace.instance().event("attack", "nothing walkable reached " + what
                    + ", so it is looking again");
        }
        SearchJob job = NavigatorAgent.instance().navigator()
                .searchFor(goal, player.getBlockX(), player.getBlockY(), player.getBlockZ(),
                        tuning -> tuning
                                .allowingWork(settings.breakBlocks(), settings.placeBlocks())
                                .allowingSprint(settings.sprint()));
        if (job == null) {
            return;
        }
        pilot.await(job, Objective.silently(goal, what));
        retry = settings.retryTicks();
        replan = settings.replanTicks();
        Trace.instance().event("attack", "searching for " + what);
    }

    private boolean walkStillCounts(Pilot pilot, Goal goal) {
        int[] destination = pilot.route().destination();
        if (destination == null) {
            return false;
        }
        if (goal.reached(destination[0], destination[1], destination[2])) {
            retry = 0;
            pilot.forgetObjective();
            return true;
        }
        Trace.instance().event("attack", "the route was aiming at " + destination[0] + " "
                + destination[1] + " " + destination[2] + ", which no longer counts, "
                + "so it is searching again");
        pilot.halt();
        pilot.forgetObjective();
        return false;
    }

    private void swing(Target target, LocalPlayer player, ClientLevel level,
                       AttackSettings settings, AttackMode mode) {
        double across = MobRange.across(player, target.entity());
        if (across > settings.hitDistance()) {
            crit.forget();
            Trace.instance().pulse("attack-too-far", "attack", "standing off at "
                    + String.format("%.2f", across) + " blocks across, which is past the "
                    + String.format("%.2f", settings.hitDistance())
                    + " a hit reaches, so nothing is thrown");
            return;
        }
        Trace.instance().pulse("attack-in-range", "attack", target.label() + " is "
                + String.format("%.2f", across) + " blocks across, inside the "
                + String.format("%.2f", settings.hitDistance()) + " hit range");
        if (mode == AttackMode.CRIT) {
            crit.hop(target, player, level, settings);
            return;
        }
        spam.volley(target, player, settings);
    }

    private void watch(Target target, LocalPlayer player, AttackSettings settings) {
        if (!settings.lookAtTarget() || !inView(target, player, settings)) {
            return;
        }
        var entity = target.entity();
        double shoulder = entity.getY() + entity.getBbHeight() * SHOULDER;
        Aim aim = Aiming.lookFrom(player.getX(), player.getEyeY(), player.getZ(),
                entity.getX(), shoulder, entity.getZ());
        double limit = settings.maxLookPitch();
        Aim wanted = aim.withPitch(Math.max(-limit, Math.min(limit, aim.pitch())));
        LookController.instance().watch(Aiming.shortestFrom(LookController.instance().effective(),
                wanted));
    }

    private boolean inView(Target target, LocalPlayer player, AttackSettings settings) {
        double wanted = settings.lookDistance();
        return wanted <= 0.0D || MobRange.across(player, target.entity()) <= wanted;
    }
}
