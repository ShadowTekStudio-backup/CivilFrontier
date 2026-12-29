package net.shadowtek.civilfrontiercore.neoforge.init;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.block.entity.TownHallBlockEntity;

import java.util.function.Supplier;

public class BlockEntityInit {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, CivilFrontierCoreMod.MOD_ID);

    public static final Supplier<BlockEntityType<TownHallBlockEntity>> TOWN_HALL_BE =
            BLOCK_ENTITIES.register("town_hall_be",() -> BlockEntityType.Builder.of(
                    TownHallBlockEntity::new,BlockInit.TOWN_HALL.get()
            ).build(null));

    public static void register(IEventBus bus) {
        BLOCK_ENTITIES.register(bus);
    }
}
