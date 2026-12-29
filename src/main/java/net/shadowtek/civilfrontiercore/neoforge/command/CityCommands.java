package net.shadowtek.civilfrontiercore.neoforge.command;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.UuidArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;

import javax.annotation.Nullable;
import java.awt.*;
import java.util.List;
import java.util.UUID;

public class CityCommands {

    ///For testing, debug and creative mode only.

    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(
                Commands.literal("city")
                        .then(Commands.literal("plot")
                                .then(Commands.literal("add")
                                        .then(Commands.argument("id", UuidArgument.uuid())
                                                .then(Commands.argument("x", IntegerArgumentType.integer())
                                                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                        .then(Commands.argument("zone", StringArgumentType.string())
                                                                                .executes(context -> {
                                                                                    UUID id = UuidArgument.getUuid(context, "id");
                                                                                    City city = CityManager.getCity(context.getSource().getLevel(),id);
                                                                                    int x = IntegerArgumentType.getInteger(context, "x");
                                                                                    int y = IntegerArgumentType.getInteger(context, "y");
                                                                                    int z = IntegerArgumentType.getInteger(context, "z");
                                                                                    ZoneType type = ZoneType.valueOf(StringArgumentType.getString(context, "zone"));
                                                                                    BlockPos pos = new BlockPos(x,y,z);
                                                                                    if(city != null) {
                                                                                        CityManager.createNewPlot(context.getSource().getLevel(), city, pos, type);
                                                                                    }
                                                                                    return 1;
                                                                                })))))))

                                .then(Commands.literal("remove")
                                        .then(Commands.argument("id", UuidArgument.uuid())
                                                .then(Commands.argument("x", IntegerArgumentType.integer())
                                                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                        .executes(context -> {
                                                                            UUID id = UuidArgument.getUuid(context, "id");
                                                                            City city = CityManager.getCity(context.getSource().getLevel(),id);
                                                                            int x = IntegerArgumentType.getInteger(context, "x");
                                                                            int y = IntegerArgumentType.getInteger(context, "y");
                                                                            int z = IntegerArgumentType.getInteger(context, "z");
                                                                            BlockPos pos = new BlockPos(x,y,z);
                                                                            if(city != null) {
                                                                                CityManager.deletePlot(context.getSource().getLevel(), city, pos);
                                                                            }
                                                                            return 1;
                                                                        }))))))


                                .then(Commands.literal("info")
                                        .then(Commands.argument("id", UuidArgument.uuid())
                                                .then(Commands.argument("x", IntegerArgumentType.integer())
                                                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                        .executes(context -> {
                                                                            int x = IntegerArgumentType.getInteger(context, "x");
                                                                            int y = IntegerArgumentType.getInteger(context, "y");
                                                                            int z = IntegerArgumentType.getInteger(context, "z");
                                                                            BlockPos pos = new BlockPos(x,y,z);
                                                                            City city = CityManager.getCity(context.getSource().getLevel(),UuidArgument.getUuid(context, "id"));
                                                                            @Nullable Plot plot = CityManager.retrievePlot(city,pos);
                                                                            if(plot != null) {
                                                                            context.getSource().sendSuccess(
                                                                                    () -> Component.literal( "Plot found in " + city.getCityName() + " at " + plot.getCenter()), false);
                                                                            } else {
                                                                                context.getSource().sendSuccess(
                                                                                        () -> Component.literal( "No Plot found for " + city.getCityName() + " at " + plot.getCenter()), false);
                                                                            }
                                                                            return 1;
                                                                                }))))))
                        )
                        .then(Commands.literal("register")
                                .then(Commands.argument("id", UuidArgument.uuid())
                                        .then(Commands.argument("x", IntegerArgumentType.integer())
                                                .then(Commands.argument("y", IntegerArgumentType.integer())
                                                        .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                .executes(context -> {
                                                                    UUID id = UuidArgument.getUuid(context, "id");
                                                                    City city = CityManager.getCity(context.getSource().getLevel(),id);
                                                                    int x = IntegerArgumentType.getInteger(context, "x");
                                                                    int y = IntegerArgumentType.getInteger(context, "y");
                                                                    int z = IntegerArgumentType.getInteger(context, "z");
                                                                    BlockPos pos = new BlockPos(x,y,z);
                                                                    GlobalPos globalPos = GlobalPos.of(context.getSource().getLevel().dimension(),pos);
                                                                    CityManager.registerTownHall(context.getSource().getLevel(), city,globalPos);
                                                                    return 1;
                                                                       }))))))
                        .then(Commands.literal("unregister")
                                        .then(Commands.argument("id", UuidArgument.uuid())
                                                .then(Commands.argument("x", IntegerArgumentType.integer())
                                                        .then(Commands.argument("y", IntegerArgumentType.integer())
                                                                .then(Commands.argument("z", IntegerArgumentType.integer())
                                                                        .executes(context -> {
                                                                            UUID id = UuidArgument.getUuid(context, "id");
                                                                            City city = CityManager.getCity(context.getSource().getLevel(),id);
                                                                            int x = IntegerArgumentType.getInteger(context, "x");
                                                                            int y = IntegerArgumentType.getInteger(context, "y");
                                                                            int z = IntegerArgumentType.getInteger(context, "z");
                                                                            BlockPos pos = new BlockPos(x,y,z);
                                                                            GlobalPos globalPos = GlobalPos.of(context.getSource().getLevel().dimension(),pos);
                                                                            CityManager.removeTownHall(context.getSource().getLevel(), city,globalPos);
                                                                            return 1;
                                                                        }))))))
                        .then(Commands.literal("List")
                        .executes(
                                context -> {
                                    List<City> cities = CityManager.getCities(context.getSource().getLevel());
                                    for (City city : cities) {
                                        context.getSource().sendSuccess(
                                                () -> Component.literal(city.getCityName() + " " + city.getCityID().toString()), false);
                                    }
                                    return 1;
                                }))
                        .then(Commands.literal("create")
                                .then(Commands.argument("name", StringArgumentType.string())
                                .executes(context -> {
                                    String name = StringArgumentType.getString(context, "name");
                                    var player = context.getSource().getPlayerOrException();
                                    GlobalPos cityCentre = GlobalPos.of(player.level().dimension(),player.blockPosition());

                                    CityManager.createCity(player, name, cityCentre);
                                    return 1;
                                })))
                 .then(Commands.literal("delete")
                         .then(Commands.argument("id", UuidArgument.uuid())
                                .executes(context -> {
                                    UUID id = UuidArgument.getUuid(context, "id");
                                    if (!CityManager.deleteCity(context.getSource().getPlayerOrException(), id)) {
                                        context.getSource().sendFailure(Component.translatable("civilfrontiercore.hall.denied"));
                                        return 0;
                                    }
                                    return 1;
                                })))

        );

    }


}
