package com.asteria.progression;

/** Shared boss classification rule used by rewards, encounter tracking and UI. */
public final class BossRules {
    private BossRules() {}

    public static boolean isBoss(float maxHealth, int threshold) {
        int safeThreshold = Math.max(1, Math.min(1000000, threshold));
        return !Float.isNaN(maxHealth) && maxHealth >= (float) safeThreshold;
    }
}
