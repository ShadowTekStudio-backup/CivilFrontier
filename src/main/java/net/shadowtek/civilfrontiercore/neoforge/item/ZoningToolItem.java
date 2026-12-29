package net.shadowtek.civilfrontiercore.neoforge.item;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;
import net.shadowtek.civilfrontiercore.neoforge.block.TownHallBlock;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;

import java.util.Collection;
import java.util.UUID;

public class ZoningToolItem extends Item {
    public ZoningToolItem(Properties properties) {
        super(properties);
    }

    public static ItemStack heldBy(Player player) {
        if (player.getMainHandItem().getItem() instanceof ZoningToolItem) return player.getMainHandItem();
        if (player.getOffhandItem().getItem() instanceof ZoningToolItem) return player.getOffhandItem();
        return ItemStack.EMPTY;
    }

    public static ZoneType zone(ItemStack stack) {
        return ZoneType.valueOf(stack.getOrDefault(DataComponentsInit.ZONE_TYPE.get(), ZoneType.RESIDENTIAL.name()));
    }

    public enum Placement { READY, ROAD, OVERLAP }

    public static Placement check(Level level, BlockPos centre, ZoneType zone, Collection<Plot> plots) {
        var target = level.getBlockState(centre);
        if (target.is(BlockInit.ROAD.get()) || target.is(BlockInit.ROAD_COLLISION.get())) return Placement.ROAD;
        Plot candidate = Plot.fromCentre(centre, zone);
        for (Plot plot : plots) {
            if (plot.intersects(candidate)) return Placement.OVERLAP;
        }
        return Placement.READY;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        ItemStack stack = context.getItemInHand();
        ZoneType active = zone(stack);
        if (level.getBlockState(pos).getBlock() instanceof TownHallBlock) return InteractionResult.PASS;
        if (context.getPlayer() != null && context.getPlayer().isShiftKeyDown()) {
            ZoneType[] types = ZoneType.values();
            stack.set(DataComponentsInit.ZONE_TYPE.get(), types[(active.ordinal() + 1) % types.length].name());
            return InteractionResult.sidedSuccess(level.isClientSide());
        }

        UUID id = stack.get(DataComponentsInit.CITY_ID.get());
        if (id == null) return InteractionResult.FAIL;
        if (level instanceof ServerLevel server) {
            City city = CityManager.getCity(server, id);
            if (city == null || check(level, pos, active, city.getPlots().values()) != Placement.READY) {
                return InteractionResult.FAIL;
            }
            CityManager.createNewPlot(server, city, pos, active);
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }
}
