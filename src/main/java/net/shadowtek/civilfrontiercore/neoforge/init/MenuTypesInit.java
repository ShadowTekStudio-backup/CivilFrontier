package net.shadowtek.civilfrontiercore.neoforge.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenu;

import java.util.function.Supplier;

public class MenuTypesInit {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(BuiltInRegistries.MENU, CivilFrontierCoreMod.MOD_ID);

    public static final DeferredHolder<MenuType<?>, MenuType<TownHallMenu>> TOWN_HALL_MENU =
            MENU_TYPES.register("town_hall_menu", () -> IMenuTypeExtension.create(TownHallMenu::new));

    public static void register(IEventBus bus) {
        MENU_TYPES.register(bus);
    }
}
