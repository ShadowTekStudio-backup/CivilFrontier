package net.shadowtek.civilfrontiercore.neoforge.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.neoforge.block.entity.TownHallBlockEntity;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;
import net.shadowtek.civilfrontiercore.neoforge.init.ItemInit;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenuData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.UUID;

import static net.shadowtek.civilfrontiercore.city.CityManager.getCities;

public class TownHallBlock extends BaseEntityBlock {

    private final MapCodec<TownHallBlock> CODEC = simpleCodec(TownHallBlock::new);

    public TownHallBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.ENTITYBLOCK_ANIMATED;
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
      if(state.getBlock() != newState.getBlock()) {
          if(level.getBlockEntity(pos) instanceof TownHallBlockEntity townHallBE) {
              townHallBE.unregisterTownHall();
              level.updateNeighbourForOutputSignal(pos, this);
          }
      }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);

        if (level.isClientSide()) return;
        List<City> cities = CityManager.getCities((ServerLevel) level);
        for (City city : cities) {
            double x = city.getCityCentre().pos().getX();
            double z = city.getCityCentre().pos().getZ();
            double y = city.getCityCentre().pos().getY();
            if(pos.distToCenterSqr(x,y,z) < 50.0){
                if(level.getBlockEntity(pos) instanceof TownHallBlockEntity townHallBE) {
                    townHallBE.registerToCity(city.getCityID());
                    return;
                }
            }
        }
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (player instanceof ServerPlayer serverPlayer
                && level.getBlockEntity(pos)
                instanceof TownHallBlockEntity townHall) {
            openHall(serverPlayer, townHall);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    private void openHall(ServerPlayer player, TownHallBlockEntity hall) {
        hall.openDrawers();
        player.openMenu(hall, buf -> TownHallMenuData.from(hall.getCity(), player.getUUID()).write(buf));
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                               Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (level.isClientSide()) return ItemInteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer serverPlayer)
                || !(level.getBlockEntity(pos) instanceof TownHallBlockEntity hall)) return ItemInteractionResult.FAIL;
        if (stack.is(ItemInit.ZONING_TOOL.get())) {
            UUID id = stack.get(DataComponentsInit.CITY_ID.get());
            City city = hall.getCity();
            if (id != null && player.isShiftKeyDown()) {
                if (city != null || CityManager.getCity(serverPlayer.serverLevel(), id) == null) {
                    return ItemInteractionResult.FAIL;
                }
                hall.registerToCity(id);
                return ItemInteractionResult.CONSUME;
            }
            if (id == null && city != null) {
                stack.set(DataComponentsInit.CITY_ID.get(), city.getCityID());
                return ItemInteractionResult.CONSUME;
            }
        }
        openHall(serverPlayer, hall);
        return ItemInteractionResult.CONSUME;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TownHallBlockEntity(pos, state);
    }
}
