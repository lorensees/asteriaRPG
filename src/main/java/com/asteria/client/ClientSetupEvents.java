package com.asteria.client;

import com.asteria.ASTERIA;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.util.InputMappings;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = ASTERIA.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetupEvents {
    public static final KeyBinding OPEN_RPG = new KeyBinding(
            "key.asteria.open_menu", InputMappings.Type.KEYSYM, GLFW.GLFW_KEY_P,
            "key.categories.asteria"
    );

    private ClientSetupEvents() {}

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            ClientRegistry.registerKeyBinding(OPEN_RPG);
            MinecraftForge.EVENT_BUS.register(new ClientTickHandler());
        });
    }
}
