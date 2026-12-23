package net.shadowtek.civilfrontiercore.neoforge.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;

import javax.annotation.Nullable;

public class RoadBlockItem extends BlockItem {
    public RoadBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        BlockPos clickedPos = context.getClickedPos();
        Block road = BlockInit.ROAD.get();

        BlockPos start = stack.get(DataComponentsInit.ROAD_POS_1.get());

        // First click: select an existing road.
        if (start == null) {
            if (!level.getBlockState(clickedPos).is(road)) {
                return super.useOn(context);
            }

            if (!level.isClientSide()) {
                stack.set(DataComponentsInit.ROAD_POS_1.get(), clickedPos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        // A clicked road is itself the endpoint. Otherwise, place against
        // the face that was clicked (usually the top of the ground block).
        BlockPos end = level.getBlockState(clickedPos).is(road)
                ? clickedPos
                : clickedPos.relative(context.getClickedFace());

        if (start.getY() != end.getY()
                || (start.getX() != end.getX() && start.getZ() != end.getZ())
                || start.equals(end)) {
            return InteractionResult.FAIL;
        }

        int dx = Integer.compare(end.getX(), start.getX());
        int dz = Integer.compare(end.getZ(), start.getZ());
        int length = Math.abs(end.getX() - start.getX())
                + Math.abs(end.getZ() - start.getZ());

        int blocksNeeded = 0;

        // Check every position first, so an obstacle cannot leave half a road.
        for (int i = 1; i <= length; i++) {
            BlockPos pos = start.offset(dx * i, 0, dz * i);
            BlockState state = level.getBlockState(pos);

            if (state.is(road)) {
                continue;
            }
            if (!state.canBeReplaced()) {
                return InteractionResult.FAIL;
            }
            blocksNeeded++;
        }

        Player player = context.getPlayer();
        boolean creative = player != null && player.getAbilities().instabuild;

        if (!creative && stack.getCount() < blocksNeeded) {
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            for (int i = 1; i <= length; i++) {
                BlockPos pos = start.offset(dx * i, 0, dz * i);

                if (!level.getBlockState(pos).is(road)) {
                    level.setBlock(pos, road.defaultBlockState(), 3);
                }
            }

            if (!creative) {
                stack.shrink(blocksNeeded);
            }
            stack.remove(DataComponentsInit.ROAD_POS_1.get());
        }

        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
