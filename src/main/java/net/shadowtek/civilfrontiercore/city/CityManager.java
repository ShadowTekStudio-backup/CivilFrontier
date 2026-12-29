package net.shadowtek.civilfrontiercore.city;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.level.ServerLevel;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CityManager {

    public static void createCity(ServerLevel level, String cityName, GlobalPos cityCentre) {
        CitySavedData.get(level).addCity(new City(cityName, cityCentre));
    }
    public static void createCityWithUUID(ServerLevel level, String cityName, GlobalPos cityCentre,UUID cityID) {
        CitySavedData.get(level).addCity(new City(cityName, cityCentre, cityID));
    }
    public static void saveChangesFromTownHall(ServerLevel level, City city) {
        CitySavedData.get(level).updateCity(city);
    }

    public static void deleteCity(ServerLevel level, UUID uuid) {
        @Nullable City city = getCity(level, uuid);
        if (city != null) {
            CitySavedData.get(level).removeCity(city);
        }
    }

    public static void renameCity(ServerLevel level, UUID uuid, String newName) {
        @Nullable City city = getCity(level, uuid);
        if (city != null) {
            CitySavedData.get(level).renameCity(city,newName);
        }
    }
    public static @Nullable City getCity(ServerLevel level, UUID cityId) {
        Map<UUID, City> cities = CitySavedData.get(level).getCities();
        City city = cities.get(cityId);
        if (city != null) {
            return city;
        } else  {
            return null;
        }
    }
    public static List<City> getCities(ServerLevel level) {
        return new ArrayList<>(CitySavedData.get(level).getCities().values());
    }

    public static void createNewPlot(ServerLevel level, City city, BlockPos pos, ZoneType zone) {
        Plot plot = Plot.fromCentre(pos,zone);
        Map<BlockPos, Plot> plots = city.getPlots();
        boolean shouldPlace = true;
        for (Plot p : plots.values()) {
            if (p.contains(pos)) {
                shouldPlace = false;
            }
            if(p.intersects(plot)){
                shouldPlace = false;
            }
        }
        if (shouldPlace) {
            city.mapPlot(pos,plot);
            CitySavedData.get(level).updateCity(city);
        }
    }
    public static void deletePlot(ServerLevel level, City city, BlockPos pos) {
        if (city != null) {
            city.removePlot(pos);
            CitySavedData.get(level).updateCity(city);
        }
    }
    public static void rezonePlot(ServerLevel level, UUID uuid,BlockPos pos, ZoneType zone) {
        City city = getCity(level, uuid);
        if (city != null) {
            Plot plot = city.getPlot(pos);
            if (plot != null) {
                Plot newPlot = plot.withZoneType(zone);
                city.removePlot(pos);
                city.mapPlot(pos,newPlot);
                CitySavedData.get(level).updateCity(city);
            }
        }

    }

    public static @Nullable Plot retrievePlot(City city, BlockPos pos) {
        if (city != null) {
            Plot plot = city.getPlot(pos);
            return plot;
        } else {
            return null;
        }
    }

    public static void moveCityCentre(ServerLevel level, UUID cityID, BlockPos pos) {
        City city = getCity(level, cityID);
        if (city != null) {
            city.setCityCentre(GlobalPos.of(level.dimension(),pos));
            CitySavedData.get(level).updateCity(city);
        }
    }

    public static void registerTownHall(ServerLevel level, City city, GlobalPos globalPos) {
        if (city != null && !city.getTownHalls().contains(globalPos)) {
            city.addTownHall(globalPos);
            CitySavedData.get(level).updateCity(city);
        }
    }
    public static void removeTownHall(ServerLevel level, City city, GlobalPos globalPos) {
        if (city != null) {
            city.removeTownHall(globalPos);
            CitySavedData.get(level).updateCity(city);
        }
    }

}
