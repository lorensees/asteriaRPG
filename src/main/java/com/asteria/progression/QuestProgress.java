package com.asteria.progression;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.CompoundNBT;

/** Persistent server-owned counters for the three introductory ASTERIA quests. */
public final class QuestProgress {
    private static final String KEY = "AsteriaQuestProgress";
    private int hostileKills;
    private boolean craftedGear;
    private boolean defeatedBoss;
    private boolean infusedGear;

    public int getHostileKills() { return hostileKills; }
    public boolean isCraftedGear() { return craftedGear; }
    public boolean isDefeatedBoss() { return defeatedBoss; }
    public boolean isInfusedGear() { return infusedGear; }

    /** @return true only on the transition from incomplete to complete. */
    public boolean recordHostileKill() {
        if (hostileKills >= 10) return false;
        hostileKills++;
        return hostileKills == 10;
    }

    public boolean recordCraft() {
        if (craftedGear) return false;
        craftedGear = true;
        return true;
    }

    public boolean recordBossKill() {
        if (defeatedBoss) return false;
        defeatedBoss = true;
        return true;
    }

    public boolean recordInfusion() {
        if (infusedGear) return false;
        infusedGear = true;
        return true;
    }

    public CompoundNBT save() {
        CompoundNBT tag = new CompoundNBT();
        tag.putInt("HostileKills", hostileKills);
        tag.putBoolean("CraftedGear", craftedGear);
        tag.putBoolean("DefeatedBoss", defeatedBoss);
        tag.putBoolean("InfusedGear", infusedGear);
        return tag;
    }

    public void load(CompoundNBT tag) {
        hostileKills = Math.max(0, Math.min(10, tag.getInt("HostileKills")));
        craftedGear = tag.getBoolean("CraftedGear");
        defeatedBoss = tag.getBoolean("DefeatedBoss");
        infusedGear = tag.getBoolean("InfusedGear");
    }

    public static QuestProgress get(PlayerEntity player) {
        QuestProgress data = new QuestProgress();
        CompoundNBT root = player.getPersistentData();
        if (root.contains(KEY, 10)) data.load(root.getCompound(KEY));
        return data;
    }

    public void store(PlayerEntity player) {
        player.getPersistentData().put(KEY, save());
    }

    public static void copy(PlayerEntity from, PlayerEntity to) {
        get(from).store(to);
    }
}
