package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;
import org.junit.Test;

import static org.junit.Assert.*;

/** Regression tests for progression limits and point-spending invariants. */
public class PlayerProgressionTest {

    @Test
    public void xpAwardsLevelsAndCarriesRemainder() {
        PlayerProgression data = new PlayerProgression();

        assertEquals(3, data.addXp(350L, 100, 1.0D, 100));
        assertEquals(3, data.getLevel());
        assertEquals(50L, data.getXp());
        assertEquals(3, data.getUnspentPoints());
    }

    @Test
    public void xpCannotAdvancePastConfiguredOrHardCap() {
        PlayerProgression data = new PlayerProgression();

        assertEquals(2, data.addXp(1000L, 100, 1.0D, 2));
        assertEquals(2, data.getLevel());
        assertEquals(0L, data.getXp());
        assertEquals(0, data.addXp(1000L, 100, 1.0D, 100));
        assertEquals(2, data.getLevel());
    }

    @Test
    public void attributeUpgradeRequiresPointAndRespectsCap() {
        PlayerProgression data = new PlayerProgression();

        assertFalse(data.upgradeAttribute(PlayerProgression.Attribute.STRENGTH));
        data.addXp(100L, 100, 1.0D, 100);
        assertTrue(data.upgradeAttribute(PlayerProgression.Attribute.STRENGTH));
        assertEquals(1, data.getStrength());
        assertEquals(0, data.getUnspentPoints());
        assertFalse(data.upgradeAttribute(PlayerProgression.Attribute.STRENGTH));
        assertFalse(data.upgradeAttribute(null));
    }

    @Test
    public void loadingNbtClampsUntrustedValues() {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", Integer.MAX_VALUE);
        tag.putLong("Xp", Long.MAX_VALUE);
        tag.putInt("Points", Integer.MAX_VALUE);
        tag.putInt("Strength", Integer.MAX_VALUE);
        tag.putInt("Vitality", -10);
        tag.putInt("Dexterity", 25);
        tag.putInt("Endurance", 101);

        data.load(tag);

        assertEquals(1000, data.getLevel());
        assertEquals(1_000_000_000_000L, data.getXp());
        assertEquals(10000, data.getUnspentPoints());
        assertEquals(100, data.getStrength());
        assertEquals(0, data.getVitality());
        assertEquals(25, data.getDexterity());
        assertEquals(100, data.getEndurance());
    }

    @Test
    public void nonPositiveXpDoesNotChangeProgression() {
        PlayerProgression data = new PlayerProgression();

        assertEquals(0, data.addXp(0L, 100, 1.1D, 100));
        assertEquals(0, data.addXp(-500L, 100, 1.1D, 100));
        assertEquals(0, data.getLevel());
        assertEquals(0L, data.getXp());
        assertEquals(0, data.getUnspentPoints());
    }
}
