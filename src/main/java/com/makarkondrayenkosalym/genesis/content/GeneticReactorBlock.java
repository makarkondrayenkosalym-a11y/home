package com.makarkondrayenkosalym.genesis.content;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerLevel;

public final class GeneticReactorBlock extends Block {
    public GeneticReactorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player,
                                 InteractionHand hand, BlockHitResult hit) {
        ItemStack held = player.getItemInHand(hand);
        if (!held.is(ModItems.UNSTABLE_SERUM.get())) return InteractionResult.PASS;

        if (!has(player, net.minecraft.world.item.Items.GOLDEN_APPLE)
                || !has(player, net.minecraft.world.item.Items.AMETHYST_SHARD)
                || !has(player, net.minecraft.world.item.Items.NETHER_STAR)) {
            if (!level.isClientSide) {
                player.displayClientMessage(Component.translatable("message.genesis.reactor_missing"), true);
                level.playSound(null, pos, SoundEvents.VILLAGER_NO, SoundSource.BLOCKS, 0.7F, 0.8F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }

        if (!level.isClientSide) {
            if (!player.getAbilities().instabuild) {
                held.shrink(1);
                consume(player, net.minecraft.world.item.Items.GOLDEN_APPLE);
                consume(player, net.minecraft.world.item.Items.AMETHYST_SHARD);
                consume(player, net.minecraft.world.item.Items.NETHER_STAR);
            }
            ItemStack serum = new ItemStack(ModItems.GENESIS_SERUM.get());
            if (!player.getInventory().add(serum)) player.drop(serum, false);
            level.playSound(null, pos, SoundEvents.BEACON_POWER_SELECT, SoundSource.BLOCKS, 1.5F, 0.65F);
            level.playSound(null, pos, SoundEvents.END_PORTAL_SPAWN, SoundSource.BLOCKS, 0.8F, 1.25F);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.END_ROD, pos.getX() + 0.5, pos.getY() + 1.0,
                        pos.getZ() + 0.5, 65, 0.35, 0.45, 0.35, 0.12);
                serverLevel.sendParticles(ParticleTypes.PORTAL, pos.getX() + 0.5, pos.getY() + 0.7,
                        pos.getZ() + 0.5, 90, 0.5, 0.5, 0.5, 0.8);
            }
            player.displayClientMessage(Component.translatable("message.genesis.serum_created"), true);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    private static boolean has(Player player, Item item) {
        return player.getInventory().items.stream().anyMatch(stack -> stack.is(item) && !stack.isEmpty());
    }

    private static void consume(Player player, Item item) {
        for (ItemStack stack : player.getInventory().items) {
            if (stack.is(item) && !stack.isEmpty()) {
                stack.shrink(1);
                return;
            }
        }
    }
}
