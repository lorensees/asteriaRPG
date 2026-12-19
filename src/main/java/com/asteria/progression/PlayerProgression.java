package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;

/** Server-authoritative progression data stored in the player's persistent NBT. */
public final class PlayerProgression {
    private static final String KEY = "AsteriaProgression";
    private static final int HARD_LEVEL_CAP = 1000;
    private int level;
    private long xp;
    private int unspentPoints;

    public int getLevel() { return level; }
    public long getXp() { return xp; }
    public int getUnspentPoints() { return unspentPoints; }

    public long xpToNextLevel(int baseXp) {
        if (level >= HARD_LEVEL_CAP) return Long.MAX_VALUE;
        long requirement = (long) baseXp * (level + 1L) * (level + 1L);
        return Math.max(1L, Math.min(requirement, 1_000_000_000L));
    }

    public int addXp(long amount, int baseXp, int maxLevel) {
        if (amount <= 0 || level >= Math.min(maxLevel, HARD_LEVEL_CAP)) return 0;
        xp = Math.min(1_000_000_000_000L, xp + amount);
        int gained = 0;
        int cap = Math.min(maxLevel, HARD_LEVEL_CAP);
        while (level < cap && xp >= xpToNextLevel(baseXp)) {
            xp -= xpToNextLevel(baseXp);
            level++;
            unspentPoints = Math.min(10000, unspentPoints + 1);
            gained++;
        }
        if (level >= cap) xp = 0;
        return gained;
    }

    public boolean spendPoint() {
        if (unspentPoints <= 0) return false;
        unspentPoints--;
        return true;
    }

    public CompoundNBT save() {
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", level);
        tag.putLong("Xp", xp);
        tag.putInt("Points", unspentPoints);
        return tag;
    }

    public void load(CompoundNBT tag) {
        level = Math.max(0, Math.min(HARD_LEVEL_CAP, tag.getInt("Level")));
        xp = Math.max(0L, Math.min(1_000_000_000_000L, tag.getLong("Xp")));
        unspentPoints = Math.max(0, Math.min(10000, tag.getInt("Points")));
    }

    public static PlayerProgression get(net.minecraft.entity.player.PlayerEntity player) {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT root = player.getPersistentData();
        if (root.contains(KEY, 10)) data.load(root.getCompound(KEY));
        return data;
    }

    public void store(net.minecraft.entity.player.PlayerEntity player) {
        player.getPersistentData().put(KEY, save());
    }
}
