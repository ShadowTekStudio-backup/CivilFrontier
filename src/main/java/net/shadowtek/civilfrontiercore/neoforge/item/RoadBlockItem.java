package net.shadowtek.civilfrontiercore.neoforge.item;

import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.Vec3;
import net.shadowtek.civilfrontiercore.neoforge.block.RoadBlock;

public class RoadBlockItem extends BlockItem {

    public RoadBlockItem(Block block, Properties properties) {
        super(block, properties);
    }
/*
    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        ItemStack itemstack = player.getItemInHand(usedHand);
        if(player.isShiftKeyDown() && isFoil(itemstack)) {
            return clearSelection(itemstack,level,player);
        } else {
            return super.use(level,player,usedHand);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext pContext) {
        ItemStack stack = pContext.getItemInHand();
        BlockPos pos = pContext.getClickedPos();
        Level level = pContext.getLevel();
        BlockState state = level.getBlockState(pos);
        Player player = pContext.getPlayer();

        if (player == null)
            return super.useOn(pContext);
        if (pContext.getHand() == InteractionHand.OFF_HAND)
            return super.useOn(pContext);

        Vec3 lookAngle = player.getLookAngle();

        if(!isFoil(stack)) {
            if(state.getBlock() instanceof RoadBlock) {
                return InteractionResult.SUCCESS;
            }
        }



        return super.useOn(pContext);
    }
*/



}
