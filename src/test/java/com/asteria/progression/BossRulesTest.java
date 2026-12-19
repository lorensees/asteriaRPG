package com.asteria.progression;

import org.junit.Test;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BossRulesTest {
    @Test
    public void classifiesAtConfiguredThreshold() {
        assertFalse(BossRules.isBoss(99.0F, 100));
        assertTrue(BossRules.isBoss(100.0F, 100));
        assertTrue(BossRules.isBoss(250.0F, 100));
    }

    @Test
    public void rejectsNanAndBoundsInvalidThresholds() {
        assertFalse(BossRules.isBoss(Float.NaN, 100));
        assertFalse(BossRules.isBoss(0.5F, 0));
        assertTrue(BossRules.isBoss(1.0F, 0));
        assertFalse(BossRules.isBoss(999999.0F, Integer.MIN_VALUE));
        assertTrue(BossRules.isBoss(1000000.0F, Integer.MAX_VALUE));
    }
}
