package net.shadowtek.civilfrontiercore.neoforge.item;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadBlock;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadPlacementPlan;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;

public class RoadBlockItem extends BlockItem {
    public RoadBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    private boolean clearSelection(Level level, Player player, ItemStack stack) {
        if (player == null || !player.isShiftKeyDown() || !stack.has(DataComponentsInit.ROAD_POS_1.get())) {
            return false;
        }
        if (!level.isClientSide()) {
            stack.remove(DataComponentsInit.ROAD_POS_1.get());
            player.displayClientMessage(Component.translatable("civilfrontiercore.road.cleared"), true);
        }
        return true;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (clearSelection(level, player, stack)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }
        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (clearSelection(level, player, stack)) {
            return InteractionResult.sidedSuccess(level.isClientSide());
        }
        RoadBlock road = (RoadBlock) getBlock();
        BlockPos start = stack.get(DataComponentsInit.ROAD_POS_1.get());

        // First click: select an existing road.
        if (start == null) {
            BlockPos clickedPos = road.resolveClick(level, context.getClickedPos());
            if (!level.getBlockState(clickedPos).is(road)) {
                return super.useOn(context);
            }

            if (!level.isClientSide()) {
                stack.set(DataComponentsInit.ROAD_POS_1.get(), clickedPos);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        boolean creative = player != null && player.getAbilities().instabuild;
        RoadPlacementPlan plan = RoadPlacementPlan.create(level, road, start, context.getClickedPos(),
                context.getClickedFace(), stack.getCount(), creative);
        if (plan.status() != RoadPlacementPlan.Status.READY) {
            if (!level.isClientSide() && plan.status() == RoadPlacementPlan.Status.MISSING_START) {
                stack.remove(DataComponentsInit.ROAD_POS_1.get());
            }
            return InteractionResult.FAIL;
        }

        if (!level.isClientSide()) {
            BlockState roadState = road.defaultBlockState().setValue(RoadBlock.AXIS, plan.axis());
            for (BlockPos pos : plan.planned()) {
                level.setBlock(pos, roadState, Block.UPDATE_ALL);
            }
            road.syncSurface(level, plan.planned());
            if (!creative) stack.shrink(plan.planned().size());
            stack.remove(DataComponentsInit.ROAD_POS_1.get());
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
