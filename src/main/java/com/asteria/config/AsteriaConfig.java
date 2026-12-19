package com.asteria.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class AsteriaConfig {
    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec.IntValue MAX_LEVEL;
    public static final ForgeConfigSpec.IntValue BASE_XP;
    public static final ForgeConfigSpec.DoubleValue XP_GROWTH;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("progression");
        MAX_LEVEL = builder.comment("Maximum player progression level.")
                .defineInRange("maxLevel", 1000, 1, 10000);
        BASE_XP = builder.comment("XP required for the first level.")
                .defineInRange("baseXp", 100, 1, 1000000);
        XP_GROWTH = builder.comment("XP curve multiplier per level.")
                .defineInRange("xpGrowth", 1.12D, 1.0D, 5.0D);
        builder.pop();
        COMMON_SPEC = builder.build();
    }

    private AsteriaConfig() {}
}
