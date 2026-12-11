package com.makarkondrayenkosalym.genesis.client;

import com.makarkondrayenkosalym.genesis.GenesisMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = GenesisMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    public static KeyMapping FLIGHT;
    public static KeyMapping BOOST;
    public static KeyMapping LASER;
    public static KeyMapping CYCLE_UTILITY;
    public static KeyMapping USE_UTILITY;
    public static KeyMapping DASH;
    public static KeyMapping SPEED_TOGGLE;

    private ClientModEvents() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        FLIGHT = new KeyMapping("key.genesis.flight", GLFW.GLFW_KEY_F, "key.categories.genesis");
        BOOST = new KeyMapping("key.genesis.boost", GLFW.GLFW_KEY_LEFT_CONTROL, "key.categories.genesis");
        LASER = new KeyMapping("key.genesis.laser", GLFW.GLFW_KEY_R, "key.categories.genesis");
        CYCLE_UTILITY = new KeyMapping("key.genesis.cycle_utility", GLFW.GLFW_KEY_G, "key.categories.genesis");
        USE_UTILITY = new KeyMapping("key.genesis.use_utility", GLFW.GLFW_KEY_Z, "key.categories.genesis");
        DASH = new KeyMapping("key.genesis.dash", GLFW.GLFW_KEY_X, "key.categories.genesis");
        event.register(FLIGHT);
        event.register(BOOST);
        event.register(LASER);
        event.register(CYCLE_UTILITY);
        event.register(USE_UTILITY);
        event.register(DASH);
    }
}
