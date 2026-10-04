package dev.helm.attack;

public final class AttackClock {

    private long dueAt;

    public void reset() {
        dueAt = 0L;
    }

    public void wait(int millis) {
        dueAt = System.nanoTime() + span(millis);
    }

    public boolean ready(int millis) {
        long now = System.nanoTime();
        if (now < dueAt) {
            return false;
        }
        dueAt = now + span(millis);
        return true;
    }

    private static long span(int millis) {
        return Math.max(millis, 0) * 1_000_000L;
    }
}
