package com.asteria.progression;

import net.minecraft.nbt.CompoundNBT;
import net.minecraft.entity.player.PlayerEntity;

/** Server-authoritative progression data stored in the player's persistent NBT. */
public final class PlayerProgression {
    private static final String KEY = "AsteriaProgression";
    private static final int HARD_LEVEL_CAP = 1000;
    private static final int ATTRIBUTE_CAP = 100;
    private static final long XP_CAP = 1_000_000_000_000L;

    private int level;
    private long xp;
    private int unspentPoints;
    private int strength;
    private int vitality;
    private int dexterity;
    private int endurance;

    public int getLevel() { return level; }
    public long getXp() { return xp; }
    public int getUnspentPoints() { return unspentPoints; }
    public int getStrength() { return strength; }
    public int getVitality() { return vitality; }
    public int getDexterity() { return dexterity; }
    public int getEndurance() { return endurance; }

    public long xpToNextLevel(int baseXp, double growth) {
        if (level >= HARD_LEVEL_CAP) return Long.MAX_VALUE;
        // Keep the public API safe even when called with values outside the config spec.
        double safeGrowth = (Double.isNaN(growth) || Double.isInfinite(growth))
                ? 1.0D : Math.max(1.0D, growth);
        double required = Math.max(1.0D, Math.max(1, baseXp) * Math.pow(safeGrowth, level));
        return (long) Math.min(required, 1_000_000_000L);
    }

    public int addXp(long amount, int baseXp, double growth, int maxLevel) {
        int cap = Math.max(1, Math.min(maxLevel, HARD_LEVEL_CAP));
        if (amount <= 0 || level >= cap) return 0;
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

    /** Spend exactly one point, and only if the selected attribute is below its hard cap. */
    public boolean upgradeAttribute(Attribute attribute) {
        if (attribute == null || unspentPoints <= 0 || getAttribute(attribute) >= ATTRIBUTE_CAP) return false;
        setAttribute(attribute, getAttribute(attribute) + 1);
        unspentPoints--;
        return true;
    }

    private int getAttribute(Attribute attribute) {
        switch (attribute) {
            case STRENGTH: return strength;
            case VITALITY: return vitality;
            case DEXTERITY: return dexterity;
            case ENDURANCE: return endurance;
            default: throw new IllegalArgumentException("Unknown attribute");
        }
    }

    private void setAttribute(Attribute attribute, int value) {
        int safe = Math.max(0, Math.min(ATTRIBUTE_CAP, value));
        switch (attribute) {
            case STRENGTH: strength = safe; break;
            case VITALITY: vitality = safe; break;
            case DEXTERITY: dexterity = safe; break;
            case ENDURANCE: endurance = safe; break;
            default: throw new IllegalArgumentException("Unknown attribute");
        }
    }

    public enum Attribute { STRENGTH, VITALITY, DEXTERITY, ENDURANCE }

    public CompoundNBT save() {
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("Level", level);
        tag.putLong("Xp", xp);
        tag.putInt("Points", unspentPoints);
        tag.putInt("Strength", strength);
        tag.putInt("Vitality", vitality);
        tag.putInt("Dexterity", dexterity);
        tag.putInt("Endurance", endurance);
        return tag;
    }

    public void load(CompoundNBT tag) {
        level = Math.max(0, Math.min(HARD_LEVEL_CAP, tag.getInt("Level")));
        xp = Math.max(0L, Math.min(XP_CAP, tag.getLong("Xp")));
        unspentPoints = Math.max(0, Math.min(10000, tag.getInt("Points")));
        strength = Math.max(0, Math.min(ATTRIBUTE_CAP, tag.getInt("Strength")));
        vitality = Math.max(0, Math.min(ATTRIBUTE_CAP, tag.getInt("Vitality")));
        dexterity = Math.max(0, Math.min(ATTRIBUTE_CAP, tag.getInt("Dexterity")));
        endurance = Math.max(0, Math.min(ATTRIBUTE_CAP, tag.getInt("Endurance")));
        // A capped character cannot retain spendable XP that could be replayed after reload.
        if (level >= HARD_LEVEL_CAP) xp = 0L;
    }

    public static PlayerProgression get(PlayerEntity player) {
        PlayerProgression data = new PlayerProgression();
        CompoundNBT root = player.getPersistentData();
        if (root.contains(KEY, 10)) data.load(root.getCompound(KEY));
        return data;
    }

    public void store(PlayerEntity player) {
        player.getPersistentData().put(KEY, save());
    }
}
