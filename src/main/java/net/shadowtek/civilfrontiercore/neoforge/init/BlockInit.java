package net.shadowtek.civilfrontiercore.neoforge.init;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadBlock;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadCollisionBlock;
import net.shadowtek.civilfrontiercore.neoforge.block.TownHallBlock;

import java.util.function.Supplier;


public class BlockInit {

    public static final DeferredRegister.Blocks BLOCKS =
            DeferredRegister.createBlocks(CivilFrontierCoreMod.MOD_ID);

    public static final DeferredBlock<Block> ROAD = registerBlockWithoutItem("basic_road",
            () -> new RoadBlock(BlockBehaviour.Properties.of()
                    .strength(3.0F)
                    .sound(SoundType.STONE)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    public static final DeferredBlock<Block> TOWN_HALL = registerBlock("town_hall",
            () -> new TownHallBlock(BlockBehaviour.Properties.of()
                    .sound(SoundType.WOOD)
                    .strength(1.0F)
                    .noOcclusion()));

    public static final DeferredBlock<Block> ROAD_COLLISION = registerBlockWithoutItem("road_collision",
            () -> new RoadCollisionBlock(BlockBehaviour.Properties.of()
                    .strength(-1.0F, 3600000.0F)
                    .sound(SoundType.STONE).noOcclusion()
                    .noLootTable()
                    .pushReaction(PushReaction.BLOCK)));


    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerBlockWithoutItem(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = BLOCKS.register(name, block);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        ItemInit.ITEMS.register(name, () -> new BlockItem(block.get(), new Item.Properties()));
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
