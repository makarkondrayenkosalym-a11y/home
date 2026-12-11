package com.makarkondrayenkosalym.genesis.client;

import com.makarkondrayenkosalym.genesis.GenesisMod;
import com.makarkondrayenkosalym.genesis.network.AbilityPacket;
import com.makarkondrayenkosalym.genesis.power.PlayerPowers;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = GenesisMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class ClientEvents {
    private static long lastForwardTap = 0L;
    private static boolean lastBoostState = false;

    private ClientEvents() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.getConnection() == null) {
            lastBoostState = false;
            return;
        }

        boolean wantsBoost = minecraft.screen == null
                && ClientModEvents.BOOST != null && ClientModEvents.BOOST.isDown();
        if (wantsBoost != lastBoostState) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(
                    wantsBoost ? PlayerPowers.ACTION_BOOST_ON : PlayerPowers.ACTION_BOOST_OFF));
            lastBoostState = wantsBoost;
        }
        if (minecraft.screen != null) return;

        if (ClientModEvents.FLIGHT != null && ClientModEvents.FLIGHT.consumeClick()) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_FLIGHT));
        }
        if (ClientModEvents.LASER != null && ClientModEvents.LASER.consumeClick()) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_LASER));
        }
        if (ClientModEvents.CYCLE_UTILITY != null && ClientModEvents.CYCLE_UTILITY.consumeClick()) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_CYCLE_UTILITY));
        }
        if (ClientModEvents.USE_UTILITY != null && ClientModEvents.USE_UTILITY.consumeClick()) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_USE_UTILITY));
        }
        if (ClientModEvents.DASH != null && ClientModEvents.DASH.consumeClick()) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_DASH));
        }
    }

    @SubscribeEvent
    public static void onKey(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.screen != null || event.getAction() != GLFW.GLFW_PRESS
                || event.getKey() != GLFW.GLFW_KEY_W) return;
        long now = System.currentTimeMillis();
        if (now - lastForwardTap <= 360L) {
            GenesisMod.CHANNEL.sendToServer(new AbilityPacket(PlayerPowers.ACTION_SPEED));
            lastForwardTap = 0L;
        } else {
            lastForwardTap = now;
        }
    }
}
