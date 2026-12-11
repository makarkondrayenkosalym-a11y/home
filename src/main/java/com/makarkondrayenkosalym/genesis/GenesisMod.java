package com.makarkondrayenkosalym.genesis;

import com.makarkondrayenkosalym.genesis.content.ModBlocks;
import com.makarkondrayenkosalym.genesis.content.ModItems;
import com.makarkondrayenkosalym.genesis.content.ModCreativeTabs;
import com.makarkondrayenkosalym.genesis.network.AbilityPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

@Mod(GenesisMod.MODID)
public final class GenesisMod {
    public static final String MODID = "genesis";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.ChannelBuilder
            .named(new ResourceLocation(MODID, "main"))
            .networkProtocolVersion(() -> PROTOCOL)
            .clientAcceptedVersions(PROTOCOL::equals)
            .serverAcceptedVersions(PROTOCOL::equals)
            .simpleChannel();

    public GenesisMod() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModItems.ITEMS.register(modBus);
        ModBlocks.BLOCKS.register(modBus);
        ModBlocks.ITEMS.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        CHANNEL.registerMessage(0, AbilityPacket.class, AbilityPacket::encode, AbilityPacket::decode, AbilityPacket::handle);
        MinecraftForge.EVENT_BUS.register(this);
        LOGGER.info("Genesis: Superpowers is loading");
    }
}
