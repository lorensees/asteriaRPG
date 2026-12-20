package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;
import org.junit.Test;
import static org.junit.Assert.*;

public class QuestProgressTest {
    @Test
    public void hostileKillCounterAdvancesOnlyUntilTen() {
        QuestProgress progress = new QuestProgress();
        for (int i = 1; i <= 10; i++) {
            assertTrue(progress.recordHostileKill());
            assertEquals(i, progress.getHostileKills());
        }
        assertFalse(progress.recordHostileKill());
        assertEquals(10, progress.getHostileKills());
    }

    @Test
    public void questFlagsAreOneTimeAndPersistInNbt() {
        QuestProgress progress = new QuestProgress();
        assertTrue(progress.recordCraft());
        assertFalse(progress.recordCraft());
        assertTrue(progress.recordBossKill());
        assertFalse(progress.recordBossKill());
        assertTrue(progress.recordInfusion());
        assertFalse(progress.recordInfusion());

        QuestProgress restored = new QuestProgress();
        restored.load(progress.save());
        assertTrue(restored.isCraftedGear());
        assertTrue(restored.isDefeatedBoss());
        assertTrue(restored.isInfusedGear());
    }

    @Test
    public void hostileKillCounterIsClampedWhenLoadingOldOrInvalidData() {
        CompoundNBT data = new CompoundNBT();
        data.putInt("HostileKills", 500);
        QuestProgress progress = new QuestProgress();
        progress.load(data);
        assertEquals(10, progress.getHostileKills());

        data.putInt("HostileKills", -5);
        progress.load(data);
        assertEquals(0, progress.getHostileKills());
    }
}
