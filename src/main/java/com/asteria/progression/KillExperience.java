package com.asteria.progression;

/** Overflow-safe, bounded XP reward calculation for mob and boss kills. */
public final class KillExperience {
    private KillExperience() {}

    public static long calculate(float maxHealth, boolean boss, int multiplier, int bossCap) {
        double halfHealth = (double) maxHealth / 2.0D;
        long baseReward;
        if (Double.isNaN(halfHealth) || halfHealth < 1.0D) {
            baseReward = 1L;
        } else if (Double.isInfinite(halfHealth) || halfHealth >= Long.MAX_VALUE) {
            baseReward = Long.MAX_VALUE;
        } else {
            baseReward = (long) halfHealth;
        }

        if (!boss) return Math.min(50L, baseReward);

        long safeMultiplier = Math.max(1L, Math.min(10L, (long) multiplier));
        long safeCap = Math.max(1L, Math.min(1000L, (long) bossCap));
        long scaled = baseReward > Long.MAX_VALUE / safeMultiplier
                ? Long.MAX_VALUE : baseReward * safeMultiplier;
        return Math.min(safeCap, scaled);
    }
}
