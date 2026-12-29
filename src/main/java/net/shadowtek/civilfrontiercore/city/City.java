package net.shadowtek.civilfrontiercore.city;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;

import java.util.*;


public class City {

    private final UUID cityID;
    private final UUID founderID;
    private final String founderName;
    private String name;
    private GlobalPos cityCentre;

    private Set<GlobalPos> townHalls = new HashSet<>();
    private Map<BlockPos, Plot> plots = new HashMap<>();
    private long plotRevision;

    public long getPlotRevision() {
        return plotRevision;
    }

    public City(String name, GlobalPos cityCentre, UUID cityID, UUID founderID, String founderName) {
        this.name = name;
        this.cityCentre = cityCentre;
        this.cityID = cityID;
        this.founderID = Objects.requireNonNull(founderID);
        this.founderName = Objects.requireNonNull(founderName);
    }

    public boolean isFounder(UUID playerID) {
        return founderID.equals(playerID) && !founderID.equals(net.minecraft.Util.NIL_UUID);
    }

    public String getFounderName() {
        return founderName;
    }

    void setName(String pName) {
        this.name = pName;
    }
    public String getCityName() {
        return this.name;
    }

    public UUID getCityID() {
        return this.cityID;
    }

    public GlobalPos getCityCentre() {
        return this.cityCentre;
    }
    public void moveCityCentre(GlobalPos globalPos) {
        this.cityCentre = globalPos;
    }

    public Set<GlobalPos> getTownHalls() {
        return this.townHalls;
    }
    public void addTownHall(GlobalPos globalPos) {
        this.townHalls.add(globalPos);
    }
    public void removeTownHall(GlobalPos globalPos) {
        this.townHalls.remove(globalPos);
    }
    public void setTownHalls(Set<GlobalPos> townHalls) {
        this.townHalls = townHalls;
    }

    public Map<BlockPos, Plot> getPlots() {
        return this.plots;
    }
    public Plot getPlot(BlockPos blockPos) {
        return this.plots.get(blockPos);
    }
    public void setPlots(Map<BlockPos, Plot> plots) {
        this.plots = plots;
        plotRevision++;
    }
    public void removePlot(BlockPos blockPos) {
        if (this.plots.remove(blockPos) != null) plotRevision++;
    }
    public void mapPlot(BlockPos blockPos, Plot plot) {
        this.plots.put(blockPos, plot);
        plotRevision++;
    }
    public void setCityCentre(GlobalPos globalPos) {
        this.cityCentre = globalPos;
    }

    public CompoundTag save(){

        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putUUID("cityID", this.cityID);
        compoundTag.putUUID("founderID", founderID);
        compoundTag.putString("founderName", founderName);
        compoundTag.putString("name",this.name);
        compoundTag.put("city_centre",this.savePos());
        compoundTag.put("plots",this.savePlots());
        compoundTag.put("townhalls",this.saveTownHalls());

        return compoundTag;
    }

    public CompoundTag saveTownHalls(){
        CompoundTag compoundTag = new CompoundTag();
        int n = 0;
        for(GlobalPos globalPos : this.townHalls){
            CompoundTag tag = new CompoundTag();
            tag.putInt("townhall_x",globalPos.pos().getX());
            tag.putInt("townhall_y",globalPos.pos().getY());
            tag.putInt("townhall_z",globalPos.pos().getZ());
            compoundTag.putString("dimension",this.cityCentre.dimension().location().toString());
            compoundTag.put("townhall_" + n,tag);
            n = n + 1;

        }
        return compoundTag;
    }

    public CompoundTag savePos(){
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putInt("centre_x",this.cityCentre.pos().getX());
        compoundTag.putInt("centre_y",this.cityCentre.pos().getY());
        compoundTag.putInt("centre_z",this.cityCentre.pos().getZ());
        compoundTag.putString("dimension",this.cityCentre.dimension().location().toString());
        return compoundTag;
    }

    public CompoundTag savePlots(){
        CompoundTag tag = new CompoundTag();
        int n = 0;

        for(Map.Entry<BlockPos, Plot> entry : this.plots.entrySet()){
            CompoundTag entryTag = new CompoundTag();
            BlockPos blockPos = entry.getKey();
            Plot plot = entry.getValue();
            ZoneType zoneType = plot.type();
            entryTag.putString("zoneType", zoneType.name());
            entryTag.putInt("plot_X",blockPos.getX());
            entryTag.putInt("plot_Y",blockPos.getY());
            entryTag.putInt("plot_Z",blockPos.getZ());

            tag.put("plot_" + n, entryTag);
            n = n + 1;
        }

        return tag;
    }

    public Map<BlockPos,Plot> loadPlots(CompoundTag tag){
        int n = 0;
        Map<BlockPos,Plot> map = new HashMap<>();
        while(tag.contains("plot_" + n)){

            if(!tag.contains("plot_" + n)){
                break;
            }

            CompoundTag tag1 = tag.getCompound("plot_"+ n);
            String zone = tag1.getString("zoneType");
            BlockPos pos = new BlockPos(tag1.getInt("plot_X"),tag1.getInt("plot_Y"),tag1.getInt("plot_Z"));
            Plot plot = Plot.fromCentre(pos,ZoneType.valueOf(zone));
            map.put(pos,plot);
            n = n + 1;
        }
        return map;
    }

    public City load(CompoundTag compoundTag){
        this.cityCentre = loadPos(compoundTag.getCompound("city_centre"));
        this.name = compoundTag.getString("name");
        this.plots = loadPlots(compoundTag.getCompound("plots"));
        this.townHalls = loadTownHalls(compoundTag.getCompound("townhalls"));

        return this;
    }

    public GlobalPos loadPos(CompoundTag compoundTag){
        int x = compoundTag.getInt("centre_x");
        int y = compoundTag.getInt("centre_y");
        int z = compoundTag.getInt("centre_z");

        ResourceLocation dimensionId = ResourceLocation.parse(compoundTag.getString("dimension"));
        ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimensionId);

        GlobalPos globalPos = GlobalPos.of(dimension,new BlockPos(x,y,z));

        return globalPos;
    }

    public Set<GlobalPos> loadTownHalls(CompoundTag tag){
        int n = 0;
        Set<GlobalPos> set = new HashSet<>();
        while(tag.contains("townhall_"+n)){
            if(!tag.contains("townhall_" + n)){
                break;
            }
            CompoundTag tag1 = tag.getCompound("townhall_"+ n);
            ResourceLocation dimensionId = ResourceLocation.parse(tag1.getString("dimension"));
            ResourceKey<Level> dimension = ResourceKey.create(Registries.DIMENSION, dimensionId);
            GlobalPos pos = new GlobalPos(
                    dimension,
                    new BlockPos(
                            tag1.getInt("townhall_x"),
                            tag1.getInt("townhall_y"),
                            tag1.getInt("townhall_z")
                    )
            );
            set.add(pos);
            n = n + 1;
        }
        return set;
    }

}
