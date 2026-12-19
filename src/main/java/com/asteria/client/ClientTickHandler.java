package com.asteria.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ClientTickHandler {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !ClientSetupEvents.OPEN_RPG.isPressed()) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null && minecraft.currentScreen == null) {
            minecraft.displayGuiScreen(new ProgressionScreen());
        }
    }
}
