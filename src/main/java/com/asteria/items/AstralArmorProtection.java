package com.asteria.items;

/** Pure slot-order mapping so armor balance can be tested without bootstrapping Minecraft registries. */
public final class AstralArmorProtection {
    private static final int[] VALUES = {3, 6, 8, 3};

    private AstralArmorProtection() {}

    public static int forSlotIndex(int index) {
        if (index < 0 || index >= VALUES.length) {
            throw new IllegalArgumentException("Invalid armor slot index: " + index);
        }
        return VALUES[index];
    }
}
