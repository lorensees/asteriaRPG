package com.asteria.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;

public final class ClientProgressionState {
    private static int level;
    private static long xp;
    private static long xpToNext = 100L;
    private static int points;
    private static int strength;
    private static int vitality;
    private static int dexterity;
    private static int endurance;
    private static int swordMasteryLevel;
    private static long swordMasteryXp;
    private static long swordMasteryXpToNext = Long.MAX_VALUE;
    private static int questHostileKills;
    private static boolean questCraftedGear;
    private static boolean questDefeatedBoss;
    private static boolean questInfusedGear;

    private ClientProgressionState() {}

    public static void update(int newLevel, long newXp, long newXpToNext, int newPoints,
                              int newStrength, int newVitality, int newDexterity, int newEndurance,
                              int newSwordMasteryLevel, long newSwordMasteryXp, long newSwordMasteryXpToNext) {
        level = clamp(newLevel, 0, 1000);
        xp = Math.max(0L, Math.min(1_000_000_000_000L, newXp));
        xpToNext = newXpToNext <= 0L ? Long.MAX_VALUE : newXpToNext;
        points = clamp(newPoints, 0, 10000);
        strength = clamp(newStrength, 0, 100);
        vitality = clamp(newVitality, 0, 100);
        dexterity = clamp(newDexterity, 0, 100);
        endurance = clamp(newEndurance, 0, 100);
        swordMasteryLevel = clamp(newSwordMasteryLevel, 0, 50);
        swordMasteryXp = Math.max(0L, Math.min(1_000_000L, newSwordMasteryXp));
        swordMasteryXpToNext = newSwordMasteryXpToNext <= 0L ? Long.MAX_VALUE : newSwordMasteryXpToNext;

        Screen current = Minecraft.getInstance().currentScreen;
        if (current instanceof ProgressionScreen) {
            ((ProgressionScreen) current).refreshButtons();
        }
    }

    public static void updateQuests(int hostileKills, boolean craftedGear, boolean defeatedBoss, boolean infusedGear) {
        questHostileKills = clamp(hostileKills, 0, 10);
        questCraftedGear = craftedGear;
        questDefeatedBoss = defeatedBoss;
        questInfusedGear = infusedGear;
        Screen current = Minecraft.getInstance().currentScreen;
        if (current instanceof ProgressionScreen) ((ProgressionScreen) current).refreshButtons();
    }

    public static int getQuestHostileKills() { return questHostileKills; }
    public static boolean isQuestCraftedGear() { return questCraftedGear; }
    public static boolean isQuestDefeatedBoss() { return questDefeatedBoss; }
    public static boolean isQuestInfusedGear() { return questInfusedGear; }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int getLevel() { return level; }
    public static long getXp() { return xp; }
    public static long getXpToNext() { return xpToNext; }
    public static int getPoints() { return points; }
    public static int getStrength() { return strength; }
    public static int getVitality() { return vitality; }
    public static int getDexterity() { return dexterity; }
    public static int getEndurance() { return endurance; }
    public static int getSwordMasteryLevel() { return swordMasteryLevel; }
    public static long getSwordMasteryXp() { return swordMasteryXp; }
    public static long getSwordMasteryXpToNext() { return swordMasteryXpToNext; }

    public static int getAttribute(int id) {
        switch (id) {
            case 0: return strength;
            case 1: return vitality;
            case 2: return dexterity;
            case 3: return endurance;
            default: return 0;
        }
    }
}
