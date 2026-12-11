package com.makarkondrayenkosalym.genesis.content;

import com.makarkondrayenkosalym.genesis.GenesisMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GenesisMod.MODID);

    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.genesis.main"))
            .icon(() -> new ItemStack(ModItems.GENESIS_SERUM.get()))
            .displayItems((parameters, output) -> {
                output.accept(ModItems.UNSTABLE_SERUM.get());
                output.accept(ModItems.GENESIS_SERUM.get());
                output.accept(ModBlocks.GENETIC_REACTOR.get());
            })
            .build());

    private ModCreativeTabs() {}
}
