package com.makarkondrayenkosalym.genesis.power;

import com.makarkondrayenkosalym.genesis.GenesisMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import org.joml.Vector3f;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public final class PlayerPowers {
    public static final int ACTION_FLIGHT = 0;
    public static final int ACTION_LASER = 1;
    public static final int ACTION_THERMAL = 2;
    public static final int ACTION_DASH = 3;
    public static final int ACTION_SPEED = 4;
    public static final int ACTION_BOOST_ON = 5;
    public static final int ACTION_BOOST_OFF = 6;
    public static final int ACTION_CYCLE_UTILITY = 7;
    public static final int ACTION_USE_UTILITY = 8;

    private static final String ROOT = "genesis_";
    private static final String HAS_POWERS = ROOT + "empowered";
    private static final String FLIGHT = ROOT + "flight";
    private static final String BOOST = ROOT + "boost";
    private static final String LASER = ROOT + "laser";
    private static final String THERMAL = ROOT + "thermal";
    private static final String SPEED = ROOT + "speed";
    private static final String UTILITY = ROOT + "utility";
    private static final String TICK = ROOT + "tick";
    private static final String DASH_COOLDOWN = ROOT + "dash_cooldown";
    private static final String UTILITY_COOLDOWN = ROOT + "utility_cooldown";
    private static final String WAS_AIRBORNE = ROOT + "was_airborne";
    private static final String LAST_FALL_SPEED = ROOT + "last_fall_speed";
    private static final String ORIGINAL_FLY_SPEED = ROOT + "original_fly_speed";
    private static final UUID HEALTH_MODIFIER_ID = UUID.fromString("d3a9c2a1-6db4-4a14-9f35-4f2e9f1a1201");

    private static final float LASER_DAMAGE = 5.0F;
    private static final double MAX_GROUND_SPEED = 1.55D;
    private static final float CREATIVE_FLIGHT_SPEED = 0.05F;
    private static final float BOOST_FLIGHT_SPEED = CREATIVE_FLIGHT_SPEED * 5.0F;

    private static final DustParticleOptions LASER_RED =
            new DustParticleOptions(new Vector3f(1.0F, 0.015F, 0.005F), 1.85F);
    private static final DustParticleOptions LASER_ORANGE =
            new DustParticleOptions(new Vector3f(1.0F, 0.28F, 0.015F), 1.25F);
    private static final DustParticleOptions LASER_CORE =
            new DustParticleOptions(new Vector3f(1.0F, 0.86F, 0.62F), 0.72F);
    private static final DustParticleOptions AURA_RED =
            new DustParticleOptions(new Vector3f(0.95F, 0.015F, 0.08F), 1.2F);

    private PlayerPowers() {}

    public static boolean hasPowers(Player player) {
        return player.getPersistentData().getBoolean(HAS_POWERS);
    }

    public static void grant(Player player) {
        CompoundTag data = player.getPersistentData();
        data.putBoolean(HAS_POWERS, true);
        data.putBoolean(FLIGHT, false);
        data.putBoolean(BOOST, false);
        data.putBoolean(LASER, false);
        data.putBoolean(THERMAL, false);
        data.putBoolean(SPEED, false);
        data.putInt(UTILITY, 0);
        data.putFloat(ORIGINAL_FLY_SPEED, player.getAbilities().getFlyingSpeed());
        applyPermanentStats(player);
        player.setHealth(player.getMaxHealth());

        if (player instanceof ServerPlayer serverPlayer) {
            award(serverPlayer, "root", "impossible");
            award(serverPlayer, "become_god", "became_god");
            ServerLevel level = serverPlayer.serverLevel();
            Vec3 center = player.position().add(0, 1.0, 0);
            level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 3, 0.4, 0.5, 0.4, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 180, 0.85, 1.1, 0.85, 0.22);
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 2, 0, 0, 0, 0);
            level.sendParticles(AURA_RED, center.x, center.y, center.z, 90, 0.6, 0.8, 0.6, 0.12);
            level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.5F, 1.0F);
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.6F, 0.72F);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.3F, 0.7F);
        }
        player.displayClientMessage(Component.translatable("message.genesis.powers_received"), true);
    }

    public static void copyData(Player original, Player replacement) {
        CompoundTag oldData = original.getPersistentData();
        CompoundTag newData = replacement.getPersistentData();
        for (String key : List.of(HAS_POWERS, FLIGHT, BOOST, LASER, THERMAL, SPEED, WAS_AIRBORNE)) {
            if (oldData.contains(key)) newData.putBoolean(key, oldData.getBoolean(key));
        }
        for (String key : List.of(UTILITY, DASH_COOLDOWN, UTILITY_COOLDOWN, TICK)) {
            if (oldData.contains(key)) newData.putInt(key, oldData.getInt(key));
        }
        if (oldData.contains(ORIGINAL_FLY_SPEED)) {
            newData.putFloat(ORIGINAL_FLY_SPEED, oldData.getFloat(ORIGINAL_FLY_SPEED));
        }
        if (hasPowers(replacement)) {
            newData.putBoolean(FLIGHT, false);
            newData.putBoolean(BOOST, false);
            newData.putBoolean(LASER, false);
            newData.putBoolean(SPEED, false);
            applyPermanentStats(replacement);
            replacement.setHealth(replacement.getMaxHealth());
        }
    }

    public static void handleAction(ServerPlayer player, int action) {
        if (!hasPowers(player)) return;
        CompoundTag data = player.getPersistentData();
        switch (action) {
            case ACTION_FLIGHT -> setFlight(player, !data.getBoolean(FLIGHT));
            case ACTION_LASER -> {
                boolean enabled = !data.getBoolean(LASER);
                data.putBoolean(LASER, enabled);
                player.serverLevel().playSound(null, player.blockPosition(),
                        enabled ? SoundEvents.BEACON_ACTIVATE : SoundEvents.BEACON_DEACTIVATE,
                        SoundSource.PLAYERS, enabled ? 1.25F : 0.7F, enabled ? 0.55F : 0.8F);
                if (enabled) {
                    award(player, "first_laser", "first_laser");
                    Vec3 eyes = player.getEyePosition();
                    player.serverLevel().sendParticles(ParticleTypes.FLASH, eyes.x, eyes.y, eyes.z, 1, 0, 0, 0, 0);
                    player.serverLevel().sendParticles(LASER_RED, eyes.x, eyes.y, eyes.z, 30, 0.12, 0.1, 0.12, 0.08);
                }
                player.displayClientMessage(Component.translatable(enabled
                        ? "message.genesis.laser_on" : "message.genesis.laser_off"), true);
            }
            case ACTION_THERMAL -> toggleThermal(player);
            case ACTION_DASH -> dash(player);
            case ACTION_SPEED -> {
                boolean enabled = !data.getBoolean(SPEED);
                data.putBoolean(SPEED, enabled);
                data.putInt(ROOT + "speed_charge", 0);
                player.displayClientMessage(Component.translatable(enabled
                        ? "message.genesis.speed_on" : "message.genesis.speed_off"), true);
            }
            case ACTION_BOOST_ON -> data.putBoolean(BOOST, true);
            case ACTION_BOOST_OFF -> data.putBoolean(BOOST, false);
            case ACTION_CYCLE_UTILITY -> cycleUtility(player);
            case ACTION_USE_UTILITY -> useUtility(player);
            default -> { }
        }
    }

    private static void setFlight(ServerPlayer player, boolean enabled) {
        CompoundTag data = player.getPersistentData();
        data.putBoolean(FLIGHT, enabled);
        if (!data.contains(ORIGINAL_FLY_SPEED)) {
            data.putFloat(ORIGINAL_FLY_SPEED, player.getAbilities().getFlyingSpeed());
        }
        var abilities = player.getAbilities();
        if (enabled) {
            abilities.mayfly = true;
            abilities.flying = true;
            abilities.setFlyingSpeed(data.getBoolean(BOOST) ? BOOST_FLIGHT_SPEED : CREATIVE_FLIGHT_SPEED);
            award(player, "first_flight", "first_flight");
            player.displayClientMessage(Component.translatable("message.genesis.flight_on"), true);
        } else {
            data.putBoolean(BOOST, false);
            abilities.flying = false;
            if (!abilities.instabuild && !player.isSpectator()) abilities.mayfly = false;
            abilities.setFlyingSpeed(data.getFloat(ORIGINAL_FLY_SPEED));
            player.displayClientMessage(Component.translatable("message.genesis.flight_off"), true);
        }
        player.onUpdateAbilities();
        player.serverLevel().playSound(null, player.blockPosition(),
                enabled ? SoundEvents.ELYTRA_FLYING : SoundEvents.ARMOR_EQUIP_ELYTRA,
                SoundSource.PLAYERS, enabled ? 1.0F : 0.8F, enabled ? 0.75F : 0.65F);
    }

    private static void dash(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.getInt(DASH_COOLDOWN) > 0) {
            player.displayClientMessage(Component.translatable("message.genesis.dash_recharging"), true);
            return;
        }

        Vec3 direction = player.getLookAngle().normalize();
        Vec3 velocity = direction.scale(3.65D).add(0.0D, 0.28D, 0.0D);
        player.setDeltaMovement(velocity);
        player.hasImpulse = true;
        player.hurtMarked = true;
        player.fallDistance = 0.0F;
        data.putInt(DASH_COOLDOWN, 24);

        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(0, 0.9, 0);
        Vec3 trail = direction.scale(-1.0D);
        for (int i = 0; i < 7; i++) {
            Vec3 point = pos.add(trail.scale(i * 0.48D));
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 12, 0.28, 0.25, 0.28, 0.12);
            level.sendParticles(LASER_RED, point.x, point.y, point.z, 7, 0.2, 0.2, 0.2, 0.04);
            if (i % 2 == 0) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, 8, 0.16, 0.16, 0.16, 0.08);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH,
                SoundSource.PLAYERS, 4.0F, 0.55F);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.PLAYERS, 3.0F, 0.72F);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 2.7F, 0.6F);
        award(player, "first_dash", "first_dash");
    }

    private static void toggleThermal(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        boolean enabled = !data.getBoolean(THERMAL);
        data.putBoolean(THERMAL, enabled);
        player.serverLevel().playSound(null, player.blockPosition(),
                enabled ? SoundEvents.BEACON_ACTIVATE : SoundEvents.NOTE_BLOCK_CHIME.value(),
                SoundSource.PLAYERS, 0.85F, enabled ? 1.5F : 0.85F);
        if (enabled) award(player, "thermal_sight", "thermal_sight");
        player.displayClientMessage(Component.translatable(enabled
                ? "message.genesis.thermal_on" : "message.genesis.thermal_off"), true);
    }

    private static void cycleUtility(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        int selected = (data.getInt(UTILITY) + 1) % 4;
        data.putInt(UTILITY, selected);
        player.displayClientMessage(Component.translatable("message.genesis.utility_selected_" + selected), true);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(),
                SoundSource.PLAYERS, 0.8F, 0.85F + selected * 0.22F);
    }

    private static void useUtility(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        int selected = data.getInt(UTILITY);
        if (selected == 0) {
            toggleThermal(player);
            award(player, "first_utility", "first_utility");
            return;
        }
        if (data.getInt(UTILITY_COOLDOWN) > 0) {
            player.displayClientMessage(Component.translatable("message.genesis.utility_recharging"), true);
            return;
        }

        data.putInt(UTILITY_COOLDOWN, selected == 2 ? 55 : 35);
        award(player, "first_utility", "first_utility");
        switch (selected) {
            case 1 -> forcePush(player);
            case 2 -> sonicRoar(player);
            case 3 -> energyNova(player);
            default -> { }
        }
    }

    private static void forcePush(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 origin = player.getEyePosition();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = horizontalRight(look);
        for (int i = 1; i <= 16; i++) {
            Vec3 point = origin.add(look.scale(i * 0.78D));
            double width = 0.15D + i * 0.055D;
            level.sendParticles(ParticleTypes.CLOUD, point.x, point.y, point.z, 5, width, width * 0.7, width, 0.035);
            level.sendParticles(LASER_RED, point.x, point.y, point.z, 3, width * 0.45, width * 0.4, width * 0.45, 0.02);
        }
        level.sendParticles(ParticleTypes.SONIC_BOOM, origin.x, origin.y, origin.z, 1, 0, 0, 0, 0);
        AABB area = new AABB(player.position(), player.position()).inflate(13.0D, 5.0D, 13.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive())) {
            Vec3 toTarget = target.position().add(0, target.getBbHeight() * 0.45D, 0).subtract(origin);
            double distance = toTarget.length();
            if (distance > 13.0D || distance < 0.1D || look.dot(toTarget.normalize()) < 0.48D) continue;
            target.hurt(level.damageSources().playerAttack(player), 9.0F);
            Vec3 knock = look.scale(3.0D).add(0, 0.65D, 0);
            target.setDeltaMovement(target.getDeltaMovement().add(knock));
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 0.8, target.getZ(),
                    18, 0.35, 0.45, 0.35, 0.16);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 2.2F, 1.15F);
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SHOOT,
                SoundSource.PLAYERS, 1.8F, 0.65F);
        award(player, "force_push", "force_push");
    }

    private static void sonicRoar(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 1.0, 0);
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 150, 2.2, 1.0, 2.2, 0.2);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 100, 2.6, 1.2, 2.6, 0.16);
        level.sendParticles(AURA_RED, center.x, center.y, center.z, 100, 2.0, 0.8, 2.0, 0.12);
        AABB area = new AABB(player.position(), player.position()).inflate(14.0D, 5.0D, 14.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive())) {
            double distance = Math.max(0.1D, target.distanceTo(player));
            target.hurt(level.damageSources().playerAttack(player), 14.0F);
            Vec3 push = target.position().subtract(player.position()).normalize()
                    .scale(3.8D - Math.min(1.5D, distance * 0.07D)).add(0, 0.9D, 0);
            target.setDeltaMovement(target.getDeltaMovement().add(push));
            target.hurtMarked = true;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN,
                SoundSource.PLAYERS, 2.1F, 0.72F);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 3.0F, 0.45F);
        award(player, "sonic_roar", "sonic_roar");
    }

    private static void energyNova(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position().add(0, 0.9, 0);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y, center.z, 8, 0.7, 0.55, 0.7, 0.02);
        level.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 150, 2.1, 1.2, 2.1, 0.14);
        level.sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 45, 1.8, 0.8, 1.8, 0.08);
        level.sendParticles(ParticleTypes.SMOKE, center.x, center.y, center.z, 90, 1.8, 1.0, 1.8, 0.1);
        level.sendParticles(AURA_RED, center.x, center.y, center.z, 100, 1.8, 0.9, 1.8, 0.12);
        AABB area = new AABB(player.position(), player.position()).inflate(9.0D, 4.0D, 9.0D);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive())) {
            double distance = Math.max(0.1D, target.distanceTo(player));
            target.hurt(level.damageSources().playerAttack(player), 12.0F);
            target.setSecondsOnFire(6);
            Vec3 push = target.position().subtract(player.position()).normalize()
                    .scale(2.4D - Math.min(0.8D, distance * 0.06D)).add(0, 0.75D, 0);
            target.setDeltaMovement(target.getDeltaMovement().add(push));
            target.hurtMarked = true;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST,
                SoundSource.PLAYERS, 2.7F, 0.65F);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 2.5F, 0.8F);
        award(player, "energy_nova", "energy_nova");
    }

    public static void tick(Player player) {
        if (!hasPowers(player) || !(player.level() instanceof ServerLevel level)) return;
        CompoundTag data = player.getPersistentData();
        int tick = data.getInt(TICK) + 1;
        data.putInt(TICK, tick);

        if (tick % 40 == 0) applyPermanentStats(player);

        int dashCooldown = data.getInt(DASH_COOLDOWN);
        if (dashCooldown > 0) data.putInt(DASH_COOLDOWN, dashCooldown - 1);
        int utilityCooldown = data.getInt(UTILITY_COOLDOWN);
        if (utilityCooldown > 0) data.putInt(UTILITY_COOLDOWN, utilityCooldown - 1);

        var abilities = player.getAbilities();
        if (data.getBoolean(FLIGHT)) {
            if (!abilities.mayfly || !abilities.flying) {
                abilities.mayfly = true;
                abilities.flying = true;
                if (player instanceof ServerPlayer serverPlayer) serverPlayer.onUpdateAbilities();
            }
            float targetSpeed = data.getBoolean(BOOST) ? BOOST_FLIGHT_SPEED : CREATIVE_FLIGHT_SPEED;
            if (Math.abs(abilities.getFlyingSpeed() - targetSpeed) > 0.0005F) {
                abilities.setFlyingSpeed(targetSpeed);
                if (player instanceof ServerPlayer serverPlayer) serverPlayer.onUpdateAbilities();
            }
        } else if (data.getBoolean(BOOST)) {
            data.putBoolean(BOOST, false);
            if (data.contains(ORIGINAL_FLY_SPEED)) {
                abilities.setFlyingSpeed(data.getFloat(ORIGINAL_FLY_SPEED));
                if (player instanceof ServerPlayer serverPlayer) serverPlayer.onUpdateAbilities();
            }
        }

        if (data.getBoolean(SPEED) && player.isSprinting() && !data.getBoolean(FLIGHT)) {
            int charge = Math.min(32, data.getInt(ROOT + "speed_charge") + 1);
            data.putInt(ROOT + "speed_charge", charge);
            Vec3 direction = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
            if (direction.lengthSqr() > 0.0001D) {
                direction = direction.normalize();
                double speed = Math.min(MAX_GROUND_SPEED, 0.18D + charge * 0.045D);
                Vec3 current = player.getDeltaMovement();
                player.setDeltaMovement(direction.x * speed, current.y, direction.z * speed);
                player.hasImpulse = true;
                if (tick % 2 == 0) {
                    level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.12, player.getZ(),
                            5, 0.26, 0.12, 0.26, 0.05);
                    level.sendParticles(LASER_RED, player.getX(), player.getY() + 0.45, player.getZ(),
                            3, 0.2, 0.22, 0.2, 0.025);
                }
                if (charge == 8) level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                        SoundSource.PLAYERS, 0.9F, 0.65F);
            }
        } else if (data.getInt(ROOT + "speed_charge") > 0) {
            data.putInt(ROOT + "speed_charge", Math.max(0, data.getInt(ROOT + "speed_charge") - 2));
        }

        trackLanding(player, level, data);
        if (data.getBoolean(LASER)) fireLaser(player, level, tick);
        if (data.getBoolean(THERMAL) && tick % 8 == 0) updateThermalVision(player, level);
    }

    private static void trackLanding(Player player, ServerLevel level, CompoundTag data) {
        if (!player.onGround()) {
            double currentY = player.getDeltaMovement().y;
            if (!data.getBoolean(WAS_AIRBORNE)) {
                data.putDouble(LAST_FALL_SPEED, currentY);
            } else {
                data.putDouble(LAST_FALL_SPEED, Math.min(data.getDouble(LAST_FALL_SPEED), currentY));
            }
            data.putBoolean(WAS_AIRBORNE, true);
            return;
        }

        if (!data.getBoolean(WAS_AIRBORNE)) return;
        double fallSpeed = data.getDouble(LAST_FALL_SPEED);
        data.putBoolean(WAS_AIRBORNE, false);
        boolean boostedDive = data.getBoolean(BOOST) && data.getBoolean(FLIGHT) && fallSpeed < -0.16D;
        if (fallSpeed < -0.58D || boostedDive) {
            double impact = Math.abs(fallSpeed) * (boostedDive ? 4.0D : 1.7D);
            shockwave(player, level, Math.min(14.0D, 7.0D + impact), boostedDive);
        }
    }

    private static void shockwave(Player player, ServerLevel level, double radius, boolean superImpact) {
        Vec3 center = player.position();
        int cloudCount = superImpact ? 190 : 125;
        int sparkCount = superImpact ? 145 : 80;
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.12, center.z, 5, 0.35, 0.08, 0.35, 0.0);
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y + 0.65, center.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.12, center.z, cloudCount, 1.9, 0.18, 1.9, 0.2);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.25, center.z, sparkCount, 1.65, 0.5, 1.65, 0.22);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.25, center.z, 90, 1.6, 0.45, 1.6, 0.18);
        level.sendParticles(AURA_RED, center.x, center.y + 0.2, center.z, 110, 1.5, 0.24, 1.5, 0.13);

        for (int ring = 1; ring <= 4; ring++) {
            double ringRadius = ring * (superImpact ? 2.2D : 1.6D);
            for (int i = 0; i < 28; i++) {
                double angle = (Math.PI * 2.0D * i) / 28.0D;
                double x = center.x + Math.cos(angle) * ringRadius;
                double z = center.z + Math.sin(angle) * ringRadius;
                level.sendParticles(ParticleTypes.POOF, x, center.y + 0.08, z, 2, 0.12, 0.08, 0.12, 0.04);
            }
        }

        int broken = breakImpactCrater(player, level, superImpact);
        AABB area = new AABB(center, center).inflate(radius, 4.0D, radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area,
                entity -> entity != player && entity.isAlive())) {
            double distance = Math.max(0.1D, target.distanceTo(player));
            if (distance > radius) continue;
            float damage = (float) Math.max(7.0D, (superImpact ? 34.0D : 25.0D) - distance * 1.5D);
            target.hurt(level.damageSources().playerAttack(player), damage);
            Vec3 push = target.position().subtract(center).normalize()
                    .scale(superImpact ? 3.0D : 2.1D).add(0, superImpact ? 1.05D : 0.7D, 0);
            target.setDeltaMovement(target.getDeltaMovement().add(push));
            target.hurtMarked = true;
        }

        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, superImpact ? 4.0F : 3.2F, superImpact ? 0.48F : 0.65F);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND,
                SoundSource.PLAYERS, superImpact ? 2.0F : 1.3F, 0.55F);
        if (broken > 0 || superImpact) award(player, "ground_breaker", "ground_breaker");
    }

    private static int breakImpactCrater(Player player, ServerLevel level, boolean superImpact) {
        int broken = 0;
        int radius = superImpact ? 3 : 2;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int distanceSquared = dx * dx + dz * dz;
                if (distanceSquared > radius * radius + 1) continue;
                int depth = superImpact && distanceSquared <= 2 ? 2 : 1;
                for (int dy = 0; dy < depth; dy++) {
                    BlockPos pos = BlockPos.containing(player.getX() + dx, player.getY() - 0.02D - dy,
                            player.getZ() + dz);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir() || level.getBlockEntity(pos) != null || !isNaturalCraterBlock(state, level, pos)) {
                        continue;
                    }
                    level.levelEvent(2001, pos, Block.getId(state));
                    if (level.destroyBlock(pos, false)) broken++;
                }
            }
        }
        return broken;
    }

    private static boolean isNaturalCraterBlock(BlockState state, ServerLevel level, BlockPos pos) {
        if (state.is(BlockTags.DIRT) || state.is(BlockTags.BASE_STONE_OVERWORLD)
                || state.is(Blocks.SAND) || state.is(Blocks.RED_SAND)
                || state.is(Blocks.GRAVEL) || state.is(Blocks.CLAY) || state.is(Blocks.MUD)) {
            float hardness = state.getDestroySpeed(level, pos);
            return hardness >= 0.0F && hardness <= 6.0F;
        }
        return false;
    }

    private static void fireLaser(Player player, ServerLevel level, int tick) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 right = horizontalRight(look);
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        Set<Integer> damaged = new HashSet<>();
        Vec3[] impacts = new Vec3[2];

        for (int beamIndex = 0; beamIndex < 2; beamIndex++) {
            double side = beamIndex == 0 ? -1.0D : 1.0D;
            Vec3 beamDirection = look.add(right.scale(side * 0.012D)).normalize();
            Vec3 start = player.getEyePosition().add(look.scale(0.32D)).add(right.scale(side * 0.115D));
            Vec3 desiredEnd = start.add(beamDirection.scale(80.0D));
            BlockHitResult blockHit = level.clip(new ClipContext(start, desiredEnd,
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
            Vec3 end = blockHit.getType() == HitResult.Type.MISS ? desiredEnd : blockHit.getLocation();
            impacts[beamIndex] = end;
            double distance = start.distanceTo(end);

            for (double d = 0.0D; d < distance; d += 0.62D) {
                Vec3 point = start.add(beamDirection.scale(d));
                double spiralAngle = d * 4.0D + tick * 0.72D + beamIndex * Math.PI;
                Vec3 spiral = right.scale(Math.cos(spiralAngle) * 0.045D)
                        .add(up.scale(Math.sin(spiralAngle) * 0.045D));
                Vec3 outer = point.add(spiral);
                level.sendParticles(LASER_RED, point.x, point.y, point.z, 2, 0.025, 0.025, 0.025, 0.0);
                level.sendParticles(LASER_CORE, point.x, point.y, point.z, 1, 0.012, 0.012, 0.012, 0.0);
                if (((int) (d * 10)) % 5 == 0) {
                    level.sendParticles(LASER_ORANGE, outer.x, outer.y, outer.z, 1, 0.02, 0.02, 0.02, 0.0);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, outer.x, outer.y, outer.z, 1,
                            0.025, 0.025, 0.025, 0.015);
                }
            }

            level.sendParticles(LASER_RED, start.x, start.y, start.z, 10, 0.045, 0.045, 0.045, 0.06);
            level.sendParticles(ParticleTypes.FLAME, start.x, start.y, start.z, 5, 0.035, 0.035, 0.035, 0.025);
            if (tick % 2 == 0) {
                level.sendParticles(ParticleTypes.EXPLOSION, end.x, end.y, end.z, 2, 0.15, 0.15, 0.15, 0.0);
                level.sendParticles(ParticleTypes.FLAME, end.x, end.y, end.z, 24, 0.22, 0.22, 0.22, 0.12);
                level.sendParticles(ParticleTypes.SMOKE, end.x, end.y, end.z, 12, 0.18, 0.18, 0.18, 0.06);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 14, 0.2, 0.2, 0.2, 0.12);
            }

            if (tick % 4 == 0) {
                AABB beam = new AABB(start, end).inflate(0.42D);
                for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, beam,
                        entity -> entity != player && entity.isAlive())) {
                    if (damaged.contains(target.getId())) continue;
                    if (target.getBoundingBox().inflate(0.2D).clip(start, end).isPresent()) {
                        damaged.add(target.getId());
                        target.hurt(level.damageSources().playerAttack(player), LASER_DAMAGE);
                        target.setSecondsOnFire(4);
                        target.setDeltaMovement(target.getDeltaMovement().add(beamDirection.scale(0.18D)));
                        target.hurtMarked = true;
                        Vec3 hit = target.position().add(0, target.getBbHeight() * 0.55D, 0);
                        level.sendParticles(ParticleTypes.FLASH, hit.x, hit.y, hit.z, 1, 0, 0, 0, 0);
                        level.sendParticles(ParticleTypes.CRIT, hit.x, hit.y, hit.z, 20, 0.24, 0.28, 0.24, 0.15);
                    }
                }
            }
        }

        if (tick % 20 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT,
                    SoundSource.PLAYERS, 0.95F, 0.65F);
        }
    }

    private static Vec3 horizontalRight(Vec3 look) {
        Vec3 right = new Vec3(-look.z, 0.0D, look.x);
        return right.lengthSqr() < 0.0001D ? new Vec3(1.0D, 0.0D, 0.0D) : right.normalize();
    }

    private static void updateThermalVision(Player player, ServerLevel level) {
        AABB range = new AABB(player.blockPosition()).inflate(56.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, range,
                target -> target != player && target.isAlive())) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 24, 0, false, false, true));
        }
        Vec3 eyes = player.getEyePosition();
        level.sendParticles(ParticleTypes.END_ROD, eyes.x, eyes.y, eyes.z, 3, 0.12, 0.12, 0.12, 0.02);
        level.sendParticles(AURA_RED, eyes.x, eyes.y, eyes.z, 2, 0.08, 0.08, 0.08, 0.01);
    }

    private static void award(Player player, String advancementId, String criterion) {
        if (!(player instanceof ServerPlayer serverPlayer) || serverPlayer.getServer() == null) return;
        Advancement advancement = serverPlayer.getServer().getAdvancements()
                .getAdvancement(new ResourceLocation(GenesisMod.MODID, advancementId));
        if (advancement != null) serverPlayer.getAdvancements().award(advancement, criterion);
    }

    public static void awardSuperJump(Player player) {
        if (player instanceof ServerPlayer serverPlayer && hasPowers(player)) {
            award(serverPlayer, "super_jump", "super_jump");
        }
    }

    public static void applyPermanentStats(Player player) {
        AttributeInstance health = player.getAttribute(Attributes.MAX_HEALTH);
        if (health != null && health.getModifier(HEALTH_MODIFIER_ID) == null) {
            health.addPermanentModifier(new AttributeModifier(HEALTH_MODIFIER_ID,
                    "Genesis superhuman vitality", 40.0D, AttributeModifier.Operation.ADDITION));
        }
    }

    public static void applyDamageReduction(LivingEntity entity, net.minecraftforge.event.entity.living.LivingHurtEvent event) {
        if (entity instanceof Player player && hasPowers(player)) {
            event.setAmount(event.getAmount() * 0.10F);
        }
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof Player attacker && hasPowers(attacker)
                && !(entity instanceof Player target && hasPowers(target))) {
            event.setAmount(event.getAmount() * 4.0F);
        }
    }
}
