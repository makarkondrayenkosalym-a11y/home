package com.makarkondrayenkosalym.genesis.power;

import com.makarkondrayenkosalym.genesis.GenesisMod;
import net.minecraft.advancements.Advancement;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import org.joml.Vector3f;

import java.util.List;
import java.util.UUID;

public final class PlayerPowers {
    public static final int ACTION_FLIGHT = 0;
    public static final int ACTION_LASER = 1;
    public static final int ACTION_THERMAL = 2;
    public static final int ACTION_DASH = 3;
    public static final int ACTION_SPEED = 4;

    private static final String ROOT = "genesis_";
    private static final String HAS_POWERS = ROOT + "empowered";
    private static final String FLIGHT = ROOT + "flight";
    private static final String LASER = ROOT + "laser";
    private static final String THERMAL = ROOT + "thermal";
    private static final String SPEED = ROOT + "speed";
    private static final String TICK = ROOT + "tick";
    private static final String DASH_COOLDOWN = ROOT + "dash_cooldown";
    private static final String WAS_AIRBORNE = ROOT + "was_airborne";
    private static final String LAST_FALL_SPEED = ROOT + "last_fall_speed";
    private static final UUID HEALTH_MODIFIER_ID = UUID.fromString("d3a9c2a1-6db4-4a14-9f35-4f2e9f1a1201");
    private static final float LASER_DAMAGE = 3.5F;
    private static final double MAX_FLIGHT_SPEED = 1.85D;
    private static final double MAX_GROUND_SPEED = 1.25D;
    private static final DustParticleOptions LASER_RED = new DustParticleOptions(new Vector3f(1.0F, 0.025F, 0.015F), 1.45F);
    private static final DustParticleOptions LASER_CORE = new DustParticleOptions(new Vector3f(1.0F, 0.55F, 0.25F), 0.8F);

    private PlayerPowers() {}

    public static boolean hasPowers(Player player) {
        return player.getPersistentData().getBoolean(HAS_POWERS);
    }

    public static void grant(Player player) {
        CompoundTag data = player.getPersistentData();
        data.putBoolean(HAS_POWERS, true);
        data.putBoolean(FLIGHT, false);
        data.putBoolean(LASER, false);
        data.putBoolean(THERMAL, false);
        data.putBoolean(SPEED, false);
        applyPermanentStats(player);
        player.setHealth(player.getMaxHealth());

        if (player instanceof ServerPlayer serverPlayer) {
            Advancement advancement = serverPlayer.getServer().getAdvancements()
                    .getAdvancement(new ResourceLocation(GenesisMod.MODID, "become_god"));
            if (advancement != null) serverPlayer.getAdvancements().award(advancement, "became_god");
            ServerLevel level = serverPlayer.serverLevel();
            level.sendParticles(ParticleTypes.EXPLOSION, player.getX(), player.getY() + 0.6,
                    player.getZ(), 2, 0.35, 0.35, 0.35, 0.0);
            level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0,
                    player.getZ(), 110, 0.7, 1.0, 0.7, 0.18);
            level.sendParticles(ParticleTypes.FLASH, player.getX(), player.getY() + 1.0,
                    player.getZ(), 1, 0, 0, 0, 0);
            level.playSound(null, player.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 0.75F, 1.25F);
            level.playSound(null, player.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.PLAYERS, 1.0F, 0.85F);
        }
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("message.genesis.powers_received"), true);
    }

    public static void copyData(Player original, Player replacement) {
        CompoundTag oldData = original.getPersistentData();
        CompoundTag newData = replacement.getPersistentData();
        for (String key : List.of(HAS_POWERS, FLIGHT, LASER, THERMAL, SPEED)) {
            if (oldData.contains(key)) newData.putBoolean(key, oldData.getBoolean(key));
        }
        if (hasPowers(replacement)) {
            newData.putBoolean(FLIGHT, false);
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
                        SoundSource.PLAYERS, 0.65F, enabled ? 1.6F : 0.9F);
            }
            case ACTION_THERMAL -> {
                boolean enabled = !data.getBoolean(THERMAL);
                data.putBoolean(THERMAL, enabled);
                player.serverLevel().playSound(null, player.blockPosition(),
                        enabled ? SoundEvents.ENDERMAN_TELEPORT.value() : SoundEvents.NOTE_BLOCK_CHIME.value(),
                        SoundSource.PLAYERS, 0.6F, enabled ? 1.5F : 0.85F);
            }
            case ACTION_DASH -> dash(player);
            case ACTION_SPEED -> data.putBoolean(SPEED, !data.getBoolean(SPEED));
            default -> { }
        }
    }

    private static void setFlight(ServerPlayer player, boolean enabled) {
        CompoundTag data = player.getPersistentData();
        data.putBoolean(FLIGHT, enabled);
        var abilities = player.getAbilities();
        if (enabled) {
            abilities.mayfly = true;
            abilities.flying = true;
        } else {
            abilities.flying = false;
            if (!abilities.instabuild && !player.isSpectator()) abilities.mayfly = false;
        }
        player.onUpdateAbilities();
        player.serverLevel().playSound(null, player.blockPosition(),
                enabled ? SoundEvents.ELYTRA_FLYING : SoundEvents.ARMOR_EQUIP_ELYTRA,
                SoundSource.PLAYERS, 0.8F, enabled ? 1.1F : 0.7F);
    }

    private static void dash(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        if (data.getInt(DASH_COOLDOWN) > 0) return;
        Vec3 direction = player.getLookAngle().normalize();
        player.setDeltaMovement(direction.scale(2.45D).add(0.0D, 0.12D, 0.0D));
        player.hasImpulse = true;
        data.putInt(DASH_COOLDOWN, 28);
        ServerLevel level = player.serverLevel();
        Vec3 pos = player.position().add(0, 0.85, 0);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y, pos.z, 1, 0, 0, 0, 0);
        level.sendParticles(ParticleTypes.CLOUD, pos.x, pos.y, pos.z, 28, 0.35, 0.3, 0.35, 0.16);
        level.sendParticles(LASER_RED, pos.x, pos.y, pos.z, 35, 0.25, 0.25, 0.25, 0.08);
        level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.6F, 0.75F);
    }

    public static void tick(Player player) {
        if (!hasPowers(player) || !(player.level() instanceof ServerLevel level)) return;
        CompoundTag data = player.getPersistentData();
        int tick = data.getInt(TICK) + 1;
        data.putInt(TICK, tick);

        if (tick % 40 == 0) applyPermanentStats(player);
        int dashCooldown = data.getInt(DASH_COOLDOWN);
        if (dashCooldown > 0) data.putInt(DASH_COOLDOWN, dashCooldown - 1);

        if (data.getBoolean(FLIGHT)) {
            var abilities = player.getAbilities();
            if (!abilities.mayfly || !abilities.flying) {
                abilities.mayfly = true;
                abilities.flying = true;
                if (player instanceof ServerPlayer serverPlayer) serverPlayer.onUpdateAbilities();
            }
        }

        if (data.getBoolean(SPEED) && player.isSprinting()) {
            int charge = Math.min(24, data.getInt(ROOT + "speed_charge") + 1);
            data.putInt(ROOT + "speed_charge", charge);
            Vec3 direction = player.getLookAngle();
            if (!data.getBoolean(FLIGHT)) direction = new Vec3(direction.x, 0.0D, direction.z);
            if (direction.lengthSqr() > 0.0001D) {
                direction = direction.normalize();
                double max = data.getBoolean(FLIGHT) ? MAX_FLIGHT_SPEED : MAX_GROUND_SPEED;
                double speed = Math.min(max, 0.17D + charge * (data.getBoolean(FLIGHT) ? 0.07D : 0.045D));
                Vec3 current = player.getDeltaMovement();
                if (data.getBoolean(FLIGHT)) {
                    player.setDeltaMovement(current.scale(0.58D).add(direction.scale(speed)));
                } else {
                    player.setDeltaMovement(direction.x * speed, current.y, direction.z * speed);
                }
                player.hasImpulse = true;
                if (tick % 2 == 0) {
                    level.sendParticles(ParticleTypes.CLOUD, player.getX(), player.getY() + 0.15, player.getZ(),
                            3, 0.22, 0.12, 0.22, 0.04);
                    level.sendParticles(LASER_RED, player.getX(), player.getY() + 0.5, player.getZ(),
                            2, 0.18, 0.25, 0.18, 0.02);
                }
                if (charge == 8) level.playSound(null, player.blockPosition(), SoundEvents.FIREWORK_ROCKET_TWINKLE,
                        SoundSource.PLAYERS, 0.9F, 0.7F);
            }
        } else if (data.getInt(ROOT + "speed_charge") > 0) {
            data.putInt(ROOT + "speed_charge", Math.max(0, data.getInt(ROOT + "speed_charge") - 2));
        }

        trackLanding(player, level, data);

        if (data.getBoolean(LASER)) fireLaser(player, level, tick);
        if (data.getBoolean(THERMAL) && tick % 12 == 0) updateThermalVision(player, level);
    }

    private static void trackLanding(Player player, ServerLevel level, CompoundTag data) {
        if (!player.onGround()) {
            data.putBoolean(WAS_AIRBORNE, true);
            data.putDouble(LAST_FALL_SPEED, player.getDeltaMovement().y);
        } else if (data.getBoolean(WAS_AIRBORNE)) {
            double fallSpeed = data.getDouble(LAST_FALL_SPEED);
            data.putBoolean(WAS_AIRBORNE, false);
            if (fallSpeed < -0.78D) shockwave(player, level, Math.min(10.0D, 5.5D + Math.abs(fallSpeed)));
        }
    }

    private static void shockwave(Player player, ServerLevel level, double radius) {
        Vec3 center = player.position();
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.15, center.z, 2, 0.2, 0.05, 0.2, 0.0);
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.1, center.z, 95, 1.25, 0.12, 1.25, 0.18);
        level.sendParticles(ParticleTypes.CRIT, center.x, center.y + 0.15, center.z, 65, 1.2, 0.25, 1.2, 0.2);
        level.sendParticles(LASER_RED, center.x, center.y + 0.15, center.z, 65, 1.0, 0.2, 1.0, 0.12);
        for (int i = 0; i < 48; i++) {
            double angle = (Math.PI * 2.0D * i) / 48.0D;
            double x = center.x + Math.cos(angle) * 2.4D;
            double z = center.z + Math.sin(angle) * 2.4D;
            level.sendParticles(ParticleTypes.POOF, x, center.y + 0.12, z, 2, 0.08, 0.06, 0.08, 0.03);
        }
        AABB area = new AABB(center, center).inflate(radius, 3.0D, radius);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            double distance = Math.max(0.1D, target.distanceTo(player));
            if (distance > radius) continue;
            target.hurt(level.damageSources().playerAttack(player), (float) Math.max(5.0D, 22.0D - distance * 1.4D));
            Vec3 push = target.position().subtract(center).normalize().scale(1.9D).add(0, 0.55D, 0);
            target.setDeltaMovement(target.getDeltaMovement().add(push));
            target.hurtMarked = true;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 3.0F, 0.72F);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.0F, 0.65F);
    }

    private static void fireLaser(Player player, ServerLevel level, int tick) {
        Vec3 start = player.getEyePosition().add(player.getLookAngle().scale(0.55D));
        Vec3 look = player.getLookAngle().normalize();
        Vec3 desiredEnd = start.add(look.scale(72.0D));
        BlockHitResult blockHit = level.clip(new ClipContext(start, desiredEnd,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        Vec3 end = blockHit.getType() == HitResult.Type.MISS ? desiredEnd : blockHit.getLocation();
        double distance = start.distanceTo(end);

        if (tick % 2 == 0) {
            for (double d = 0.0D; d < distance; d += 0.55D) {
                Vec3 point = start.add(look.scale(d));
                level.sendParticles(LASER_RED, point.x, point.y, point.z, 1, 0.025, 0.025, 0.025, 0.0);
                if (((int) (d * 10)) % 3 == 0) {
                    level.sendParticles(LASER_CORE, point.x, point.y, point.z, 1, 0.015, 0.015, 0.015, 0.0);
                }
            }
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, 5, 0.15, 0.15, 0.15, 0.05);
        }

        if (tick % 5 == 0) {
            AABB beam = new AABB(start, end).inflate(0.55D);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, beam,
                    entity -> entity != player && entity.isAlive())) {
                if (target.getBoundingBox().inflate(0.25D).clip(start, end).isPresent()) {
                    target.hurt(level.damageSources().playerAttack(player), LASER_DAMAGE);
                    target.setSecondsOnFire(3);
                    target.setDeltaMovement(target.getDeltaMovement().add(look.scale(0.12D)));
                    target.hurtMarked = true;
                }
            }
        }
        if (tick % 24 == 0) level.playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT,
                SoundSource.PLAYERS, 0.55F, 1.35F);
    }

    private static void updateThermalVision(Player player, ServerLevel level) {
        AABB range = new AABB(player.blockPosition()).inflate(48.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, range,
                target -> target != player && target.isAlive())) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 28, 0, false, false, true));
        }
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getEyeY(), player.getZ(),
                2, 0.12, 0.12, 0.12, 0.01);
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
