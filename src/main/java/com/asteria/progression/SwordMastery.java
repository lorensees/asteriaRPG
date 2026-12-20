package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;

/** Bounded, persistent mastery earned by landing sword hits. */
public final class SwordMastery {
    private static final String KEY = "AsteriaSwordMastery";
    private static final int MAX_LEVEL = 50;
    private static final long MAX_XP = 1_000_000L;
    private int level;
    private long xp;

    public int getLevel() { return level; }
    public long getXp() { return xp; }
    public long xpToNext() {
        return level >= MAX_LEVEL ? Long.MAX_VALUE : 20L + (long) level * 5L;
    }

    /** Adds one legitimate hit reward and returns the number of levels gained. */
    public int awardHit() {
        if (level >= MAX_LEVEL) return 0;
        xp = Math.min(MAX_XP, xp + 1L);
        int gained = 0;
        while (level < MAX_LEVEL && xp >= xpToNext()) {
            xp -= xpToNext();
            level++;
            gained++;
        }
        if (level >= MAX_LEVEL) xp = 0L;
        return gained;
    }

    /** Cooldown guard that remains usable if a world clock is reset or moved backwards. */
    public static boolean canAwardHit(long now, long lastAward, boolean hasPreviousAward) {
        return !hasPreviousAward || now < lastAward || now - lastAward >= 10L;
    }

    public float damageMultiplier() {
        return 1.0F + Math.min(0.10F, level * 0.002F);
    }

    public CompoundNBT save() {
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", level);
        tag.putLong("Xp", xp);
        return tag;
    }

    public void load(CompoundNBT tag) {
        level = Math.max(0, Math.min(MAX_LEVEL, tag.getInt("Level")));
        xp = Math.max(0L, Math.min(MAX_XP, tag.getLong("Xp")));
        if (level >= MAX_LEVEL) xp = 0L;
    }

    public static SwordMastery get(PlayerEntity player) {
        SwordMastery mastery = new SwordMastery();
        CompoundNBT root = player.getPersistentData();
        if (root.contains(KEY, 10)) mastery.load(root.getCompound(KEY));
        return mastery;
    }

    public static void copy(PlayerEntity from, PlayerEntity to) {
        get(from).store(to);
    }

    public void store(PlayerEntity player) {
        player.getPersistentData().put(KEY, save());
    }
}
