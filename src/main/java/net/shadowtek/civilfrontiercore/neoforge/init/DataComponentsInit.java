package net.shadowtek.civilfrontiercore.neoforge.init;

import com.mojang.serialization.Codec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;

import java.util.UUID;
import java.util.function.UnaryOperator;

public class DataComponentsInit {
    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS =
            DeferredRegister.createDataComponents(CivilFrontierCoreMod.MOD_ID);


    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> ROAD_POS_1 = register("road_pos_1",
            builder -> builder.persistent(BlockPos.CODEC));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<BlockPos>> ROAD_POS_2 = register("road_pos_2",
            builder -> builder.persistent(BlockPos.CODEC));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> ZONE_TYPE = register("zone_type",
            builder -> builder.persistent(Codec.STRING));
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UUID>> CITY_ID = register("city_id",
            builder -> builder.persistent(UUIDUtil.CODEC));


    private static <T>DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(
            String name, UnaryOperator<DataComponentType.Builder<T>> builderoperator){
        return DATA_COMPONENTS.register(name, () -> builderoperator.apply(DataComponentType.builder()).build());
    }


    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }




}
