package net.shadowtek.civilfrontiercore.neoforge.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.item.RoadBlockItem;
import net.shadowtek.civilfrontiercore.neoforge.item.ZoningToolItem;

public class ItemInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CivilFrontierCoreMod.MOD_ID);

    public static final DeferredItem<RoadBlockItem> ROAD_BLOCK = ITEMS.register("basic_road",
            () -> new RoadBlockItem(BlockInit.ROAD.get(),new Item.Properties()));

    public static final DeferredItem<ZoningToolItem> ZONING_TOOL = ITEMS.register("zoning_tool",
            () -> new ZoningToolItem(new Item.Properties()));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
