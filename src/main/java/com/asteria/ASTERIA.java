package com.asteria;

import com.asteria.config.AsteriaConfig;
import com.asteria.network.AsteriaNetwork;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;

@Mod(ASTERIA.MOD_ID)
public class ASTERIA {
    public static final String MOD_ID = "asteria";

    public ASTERIA() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, AsteriaConfig.COMMON_SPEC);
        AsteriaNetwork.register();
    }
}
