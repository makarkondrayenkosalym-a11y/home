package com.makarkondrayenkosalym.genesis.content;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public final class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, "genesis");
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, "genesis");

    public static final RegistryObject<Block> GENETIC_REACTOR = BLOCKS.register("genetic_reactor",
            () -> new GeneticReactorBlock(BlockBehaviour.Properties.of()
                    .strength(5.0F, 1200.0F)
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    static {
        ITEMS.register("genetic_reactor", () -> new BlockItem(GENETIC_REACTOR.get(), new Item.Properties()));
    }

    private ModBlocks() {}
}
