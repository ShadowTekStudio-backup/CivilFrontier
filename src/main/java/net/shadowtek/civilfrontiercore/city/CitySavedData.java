package net.shadowtek.civilfrontiercore.city;

import net.minecraft.client.gui.font.providers.UnihexProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.city.plot.Plot;

import java.awt.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class CitySavedData extends SavedData {

    private static final String DATA_NAME =
            "civilfrontiercore_cities";
    private final Map<UUID, City> cities = new HashMap<>();


    public static CitySavedData get(ServerLevel level) {
        return level.getServer()
                .overworld()
                .getDataStorage()
                .computeIfAbsent(
                        new SavedData.Factory<>(
                                CitySavedData::new,
                                CitySavedData::load
                        ),
                        DATA_NAME
                );
    }



    @Override
    public CompoundTag save(CompoundTag tag,
                            HolderLookup.Provider registries
    ) {
        ListTag listTag = new ListTag();

        for(City city : cities.values()){
            CompoundTag compoundTag = city.save();
            listTag.add(compoundTag);
        }

        tag.put("Cities", listTag);
        return tag;
    }

    public static CitySavedData load(CompoundTag tag,
                                     HolderLookup.Provider registries) {
        CitySavedData data = new CitySavedData();

        ListTag cityList = tag.getList("Cities", Tag.TAG_COMPOUND);

        for (int i = 0; i < cityList.size(); i++) {
            CompoundTag compoundTag = cityList.getCompound(i);
            UUID cityID = compoundTag.getUUID("cityID");
            String cityName = compoundTag.getString("name");

            CompoundTag centre = compoundTag.getCompound("city_centre");
            int x = centre.getInt("centre_x");
            int y = centre.getInt("centre_y");
            int z = centre.getInt("centre_z");
            ResourceLocation dimensionId = ResourceLocation.parse(centre.getString("dimension"));
            ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimensionId);

            GlobalPos pos = GlobalPos.of(dimension, new BlockPos(x, y, z));
            // Never grant ownership to the first person to open an older save.
            UUID founder = compoundTag.hasUUID("founderID")
                    ? compoundTag.getUUID("founderID") : net.minecraft.Util.NIL_UUID;
            City city = new City(cityName, pos, cityID, founder, compoundTag.getString("founderName"));
            city.load(compoundTag);
            data.cities.put(cityID,city);
        }
        return data;
    }

    public void addCity(City city) {
        if (!cities.containsKey(city.getCityID())) {
            cities.put(city.getCityID(), city);
            setDirty();
        } else {
            CivilFrontierCoreMod.LOGGER.debug("City already exists!, defaulting to new city name.");
            renameCity(city, city.getCityName());
            setDirty();
        }
    }
    void removeCity(City city) {
        if(cities.containsKey(city.getCityID())) {
            cities.remove(city.getCityID());
            setDirty();
        } else {
            CivilFrontierCoreMod.LOGGER.error("City ID " + city.getCityID() + " not found!");
        }
    }
    public void updateCity(City city) {
        cities.remove(city.getCityID());
        cities.put(city.getCityID(), city);
        setDirty();
    }
    void renameCity(City city,String newName) {
        if(cities.containsKey(city.getCityID())) {
            cities.remove(city.getCityID());
            city.setName(newName);
            cities.put(city.getCityID(), city);
            setDirty();
        }
        else {
            CivilFrontierCoreMod.LOGGER.error("City ID " + city.getCityID() + " not found!");
        }
    }

    public Map<UUID, City> getCities() {
        return cities;
    }
}
