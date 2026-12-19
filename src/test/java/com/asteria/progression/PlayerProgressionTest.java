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
        assertEquals(0, data.addXp(1000L, 100, 1.0D, 2));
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
        assertEquals(0L, data.getXp());
        assertEquals(10000, data.getUnspentPoints());
        assertEquals(100, data.getStrength());
        assertEquals(0, data.getVitality());
        assertEquals(25, data.getDexterity());
        assertEquals(100, data.getEndurance());
    }

    @Test
    public void xpIsClampedBelowTheLevelCap() {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", 999);
        tag.putLong("Xp", Long.MAX_VALUE);

        data.load(tag);

        assertEquals(999, data.getLevel());
        assertEquals(1_000_000_000_000L, data.getXp());
    }

    @Test
    public void cappedLevelCannotRetainXpAfterLoadingNbt() {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", 1000);
        tag.putLong("Xp", 999999L);

        data.load(tag);

        assertEquals(1000, data.getLevel());
        assertEquals(0L, data.getXp());
        assertEquals(0, data.addXp(500L, 100, 1.1D, 1000));
        assertEquals(0L, data.getXp());
    }

    @Test
    public void saveAndLoadPreserveValidProgression() {
        PlayerProgression original = new PlayerProgression();
        original.addXp(250L, 100, 1.0D, 100);
        original.upgradeAttribute(PlayerProgression.Attribute.DEXTERITY);

        PlayerProgression restored = new PlayerProgression();
        restored.load(original.save());

        assertEquals(original.getLevel(), restored.getLevel());
        assertEquals(original.getXp(), restored.getXp());
        assertEquals(original.getUnspentPoints(), restored.getUnspentPoints());
        assertEquals(original.getDexterity(), restored.getDexterity());
    }

    @Test
    public void xpRequirementRemainsValidForInvalidGrowthInputs() {
        PlayerProgression data = new PlayerProgression();

        assertEquals(1L, data.xpToNextLevel(0, 0.0D));
        assertEquals(100L, data.xpToNextLevel(100, Double.NaN));
        assertEquals(100L, data.xpToNextLevel(100, Double.POSITIVE_INFINITY));
    }

    @Test
    public void xpRequirementIsBoundedAtHighLevels() {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", 999);
        data.load(tag);

        assertEquals(1_000_000_000L, data.xpToNextLevel(1000000, 5.0D));
        tag.putInt("Level", 1000);
        data.load(tag);
        assertEquals(Long.MAX_VALUE, data.xpToNextLevel(100, 1.0D));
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
