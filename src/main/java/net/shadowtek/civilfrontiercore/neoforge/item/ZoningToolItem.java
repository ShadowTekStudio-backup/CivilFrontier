package net.shadowtek.civilfrontiercore.neoforge.item;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;

import java.util.logging.Level;

public class ZoningToolItem extends Item {


    public ZoningToolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        if(context.getPlayer().isShiftKeyDown()) {
            ZoneType zoneType = ZoneType.valueOf(this.components().getOrDefault(DataComponentsInit.ZONE_TYPE.get(), ZoneType.RESIDENTIAL.name()));
            if(zoneType == ZoneType.RESIDENTIAL) {
                context.getItemInHand().set(DataComponentsInit.ZONE_TYPE.get(), ZoneType.COMMERCIAL.name());
            }
            if(zoneType == ZoneType.COMMERCIAL) {
                context.getItemInHand().set(DataComponentsInit.ZONE_TYPE.get(), ZoneType.INDUSTRIAL.name());
            }
            if(zoneType == ZoneType.INDUSTRIAL) {
                context.getItemInHand().set(DataComponentsInit.ZONE_TYPE.get(), ZoneType.RESIDENTIAL.name());
            }
        }

        String zoneTypeString = context.getItemInHand().getOrDefault(DataComponentsInit.ZONE_TYPE.get(), ZoneType.RESIDENTIAL.name());
        ZoneType zoneType = ZoneType.valueOf(zoneTypeString);
        Block block = context.getLevel().getBlockState(context.getClickedPos()).getBlock();

        if(block.equals(BlockInit.ROAD.get()) || block.equals(BlockInit.ROAD_COLLISION.get())) {
            return InteractionResult.FAIL;
        } else {
            if (!context.getItemInHand().has(DataComponentsInit.CITY_ID.get())) {
                return InteractionResult.FAIL;
            }
            if(!context.getLevel().isClientSide()) {
                City city = CityManager.getCity((ServerLevel) context.getLevel(), context.getItemInHand().get(DataComponentsInit.CITY_ID.get()));
                CityManager.createNewPlot((ServerLevel) context.getLevel(), city, context.getClickedPos(), zoneType);
                return InteractionResult.SUCCESS;
            }
        }
        return super.useOn(context);
    }
}
