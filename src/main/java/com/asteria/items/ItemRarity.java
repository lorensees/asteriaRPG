package com.asteria.items;

import net.minecraft.util.text.TextFormatting;

/** Stable rarity identifiers and presentation colors used by ASTERIA items. */
public enum ItemRarity {
    COMMON("common", TextFormatting.GRAY),
    UNCOMMON("uncommon", TextFormatting.GREEN),
    RARE("rare", TextFormatting.BLUE),
    EPIC("epic", TextFormatting.DARK_PURPLE),
    LEGENDARY("legendary", TextFormatting.GOLD),
    MYTHIC("mythic", TextFormatting.RED);

    private final String key;
    private final TextFormatting color;

    ItemRarity(String key, TextFormatting color) {
        this.key = key;
        this.color = color;
    }

    public String getKey() { return key; }
    public TextFormatting getColor() { return color; }

    public static ItemRarity byKey(String key) {
        for (ItemRarity rarity : values()) {
            if (rarity.key.equals(key)) return rarity;
        }
        return COMMON;
    }
}
