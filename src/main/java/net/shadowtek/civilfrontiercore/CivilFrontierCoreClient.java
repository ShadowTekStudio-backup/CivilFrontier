package net.shadowtek.civilfrontiercore;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.shadowtek.civilfrontiercore.neoforge.client.render.TownHallBlockRenderer;
import net.shadowtek.civilfrontiercore.neoforge.client.screen.TownHallScreen;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockEntityInit;
import net.shadowtek.civilfrontiercore.neoforge.init.MenuTypesInit;

@Mod(value = CivilFrontierCoreMod.MOD_ID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = CivilFrontierCoreMod.MOD_ID, value = Dist.CLIENT)
public class CivilFrontierCoreClient {
    public CivilFrontierCoreClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {

    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(MenuTypesInit.TOWN_HALL_MENU.get(), TownHallScreen::new);
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(BlockEntityInit.TOWN_HALL_BE.get(), TownHallBlockRenderer::new);
    }
}
