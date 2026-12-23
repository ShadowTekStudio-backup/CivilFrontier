package net.shadowtek.civilfrontiercore.neoforge.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;

public final class RoadCollisionBlock extends Block {
    static final VoxelShape SURFACE = Block.box(0, 0, 0, 16, 2.5, 16);

    public RoadCollisionBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SURFACE;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        return context.getItemInHand().getItem() instanceof BlockItem item
                && item.getBlock() == BlockInit.ROAD.get();
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState next, boolean moving) {
        super.onRemove(state, level, pos, next, moving);
        if (!level.isClientSide() && next.isAir()) {
            // Creative mode can break an edge independently of its road.
            ((RoadBlock) BlockInit.ROAD.get()).scheduleRepair(level, pos);
        }
    }
}
