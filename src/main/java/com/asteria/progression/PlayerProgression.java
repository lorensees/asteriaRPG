package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;

/** Server-authoritative progression data stored in the player's persistent NBT. */
public final class PlayerProgression {
    private static final String KEY = "AsteriaProgression";
    private static final int HARD_LEVEL_CAP = 1000;
    private static final long XP_CAP = 1_000_000_000_000L;
    private int level;
    private long xp;
    private int unspentPoints;

    public int getLevel() { return level; }
    public long getXp() { return xp; }
    public int getUnspentPoints() { return unspentPoints; }

    public long xpToNextLevel(int baseXp, double growth) {
        if (level >= HARD_LEVEL_CAP) return Long.MAX_VALUE;
        double required = Math.max(1.0D, baseXp * Math.pow(Math.max(1.0D, growth), level));
        return (long) Math.min(required, 1_000_000_000L);
    }

    public int addXp(long amount, int baseXp, double growth, int maxLevel) {
        int cap = Math.max(1, Math.min(maxLevel, HARD_LEVEL_CAP));
        if (amount <= 0 || level >= cap) return 0;

        // Saturating addition prevents a malicious or corrupted large XP value from wrapping negative.
        xp = amount >= XP_CAP - xp ? XP_CAP : xp + amount;
        int gained = 0;
        while (level < cap) {
            long required = xpToNextLevel(baseXp, growth);
            if (xp < required) break;
            xp -= required;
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
        xp = Math.max(0L, Math.min(XP_CAP, tag.getLong("Xp")));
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
