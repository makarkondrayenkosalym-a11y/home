package com.makarkondrayenkosalym.genesis.content;

import com.makarkondrayenkosalym.genesis.power.PlayerPowers;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "genesis");

    public static final RegistryObject<Item> UNSTABLE_SERUM = ITEMS.register("unstable_serum",
            () -> new Item(new Item.Properties().stacksTo(16).rarity(Rarity.UNCOMMON)) {
                @Override
                public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
                    tooltip.add(Component.translatable("item.genesis.unstable_serum.tooltip"));
                }
            });

    public static final RegistryObject<Item> GENESIS_SERUM = ITEMS.register("genesis_serum", GenesisSerumItem::new);

    private ModItems() {}

    private static final class GenesisSerumItem extends Item {
        private GenesisSerumItem() {
            super(new Item.Properties().stacksTo(1).rarity(Rarity.EPIC));
        }

        @Override
        public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
            tooltip.add(Component.translatable("item.genesis.genesis_serum.tooltip"));
            tooltip.add(Component.translatable("item.genesis.genesis_serum.tooltip2"));
        }

        @Override
        public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
            ItemStack stack = player.getItemInHand(hand);
            if (!level.isClientSide) {
                if (PlayerPowers.hasPowers(player)) {
                    player.displayClientMessage(Component.translatable("message.genesis.already_empowered"), true);
                } else {
                    PlayerPowers.grant(player);
                    if (!player.getAbilities().instabuild) stack.shrink(1);
                }
            }
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
    }
}
