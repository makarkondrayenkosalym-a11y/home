package com.makarkondrayenkosalym.genesis.power;

import net.minecraft.world.entity.player.Player;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import com.makarkondrayenkosalym.genesis.GenesisMod;

@Mod.EventBusSubscriber(modid = GenesisMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class PowerEvents {
    private PowerEvents() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.END && !event.player.level().isClientSide) {
            PlayerPowers.tick(event.player);
        }
    }

    @SubscribeEvent
    public static void onDamage(LivingHurtEvent event) {
        PlayerPowers.applyDamageReduction(event.getEntity(), event);
    }

    @SubscribeEvent
    public static void onJump(LivingEvent.LivingJumpEvent event) {
        if (event.getEntity() instanceof Player player && PlayerPowers.hasPowers(player)) {
            var motion = player.getDeltaMovement();
            player.setDeltaMovement(motion.x, motion.y * 2.0D, motion.z);
            player.hasImpulse = true;
            PlayerPowers.awardSuperJump(player);
        }
    }

    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        PlayerPowers.copyData(event.getOriginal(), event.getEntity());
    }
}
