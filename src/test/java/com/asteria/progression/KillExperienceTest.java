package com.asteria.progression;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

public class KillExperienceTest {
    @Test
    public void normalMobRewardRemainsCapped() {
        assertEquals(1L, KillExperience.calculate(0.0F, false, 2, 100));
        assertEquals(50L, KillExperience.calculate(500.0F, false, 2, 100));
    }

    @Test
    public void bossRewardUsesConfiguredMultiplierAndCap() {
        assertEquals(200L, KillExperience.calculate(200.0F, true, 2, 500));
        assertEquals(100L, KillExperience.calculate(1000.0F, true, 2, 100));
    }

    @Test
    public void extremeHealthCannotOverflowIntoNegativeXp() {
        assertEquals(1000L, KillExperience.calculate(Float.MAX_VALUE, true, 10, 1000));
        assertEquals(1000L, KillExperience.calculate(Float.POSITIVE_INFINITY, true, 10, 1000));
    }

    @Test
    public void invalidConfigurationValuesAreBounded() {
        assertEquals(1000L, KillExperience.calculate(100000.0F, true, Integer.MAX_VALUE, Integer.MAX_VALUE));
        assertEquals(1L, KillExperience.calculate(100.0F, true, Integer.MIN_VALUE, Integer.MIN_VALUE));
    }
}
