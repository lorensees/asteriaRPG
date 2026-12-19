package com.asteria.progression;

import org.junit.Test;
import static org.junit.Assert.*;

public class SwordMasteryTest {
    @Test
    public void hitsProgressToLevelAndBonusIsBounded() {
        SwordMastery mastery = new SwordMastery();
        for (int i = 0; i < 20; i++) mastery.awardHit();
        assertEquals(1, mastery.getLevel());
        assertEquals(1.002F, mastery.damageMultiplier(), 0.00001F);
    }

    @Test
    public void masteryCapsAtFiftyAndTenPercent() {
        SwordMastery mastery = new SwordMastery();
        for (int i = 0; i < 100000; i++) mastery.awardHit();
        assertEquals(50, mastery.getLevel());
        assertEquals(1.10F, mastery.damageMultiplier(), 0.00001F);
        assertEquals(0L, mastery.getXp());
    }

    @Test
    public void corruptedNbtIsClamped() {
        net.minecraft.nbt.CompoundNBT tag = new net.minecraft.nbt.CompoundNBT();
        tag.putInt("Level", Integer.MAX_VALUE);
        tag.putLong("Xp", Long.MAX_VALUE);
        SwordMastery mastery = new SwordMastery();
        mastery.load(tag);
        assertEquals(50, mastery.getLevel());
        assertEquals(0L, mastery.getXp());
        assertEquals(1.10F, mastery.damageMultiplier(), 0.00001F);
    }
}
