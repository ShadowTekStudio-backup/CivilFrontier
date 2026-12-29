package net.shadowtek.civilfrontiercore;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.shadowtek.civilfrontiercore.neoforge.client.render.TownHallBlockRenderer;
import net.shadowtek.civilfrontiercore.neoforge.init.*;
import net.shadowtek.civilfrontiercore.neoforge.command.CityCommands;
import net.shadowtek.civilfrontiercore.neoforge.network.NetworkHandler;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(CivilFrontierCoreMod.MOD_ID)
public class CivilFrontierCoreMod {
    public static final String MOD_ID = "civilfrontiercore";
    public static final Logger LOGGER = LogUtils.getLogger();
    public CivilFrontierCoreMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);

        BlockInit.register(modEventBus);
        BlockEntityInit.register(modEventBus);
        ItemInit.register(modEventBus);
        DataComponentsInit.register(modEventBus);
        MenuTypesInit.register(modEventBus);
        modEventBus.addListener(NetworkHandler::register);
        modEventBus.addListener(this::addCreative);
        NeoForge.EVENT_BUS.addListener(CityCommands::register);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }
    private void commonSetup(FMLCommonSetupEvent event) {
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(BlockInit.ROAD);
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
