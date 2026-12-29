package net.shadowtek.civilfrontiercore.neoforge.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenu;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockEntityInit;
import software.bernie.geckolib.animatable.GeoBlockEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import javax.annotation.Nullable;
import java.util.UUID;

public class TownHallBlockEntity extends BlockEntity implements GeoBlockEntity, MenuProvider {
    protected static final RawAnimation OPEN_LEFT_DRAWER = RawAnimation.begin().thenPlayAndHold("opentopleftdrawer");
    protected static final RawAnimation CLOSE_LEFT_DRAWER = RawAnimation.begin().thenPlayAndHold("closetopleftdrawer");
    protected static final RawAnimation OPEN_RIGHT_DRAWER = RawAnimation.begin().thenPlayAndHold("opentoprightdrawer");
    protected static final RawAnimation CLOSE_RIGHT_DRAWER = RawAnimation.begin().thenPlayAndHold("closetoprightdrawer");

    @Nullable UUID registeredCity;
    boolean playerInMenuScreen = false;

    private final AnimatableInstanceCache CACHE = GeckoLibUtil.createInstanceCache(this);
    public TownHallBlockEntity(BlockPos pos, BlockState blockState) {
        super(BlockEntityInit.TOWN_HALL_BE.get(), pos, blockState);
    }

    public void registerToCity(UUID uuid) {
        if (!(level instanceof ServerLevel server)) return;
        City city = CityManager.getCity(server, uuid);
        if (city == null) return;
        registeredCity = uuid;
        GlobalPos pos = GlobalPos.of(server.dimension(), worldPosition);
        if (city.getTownHalls().isEmpty()) city.setCityCentre(pos);
        CityManager.registerTownHall(server, city, pos);
        setChanged();
    }

    // Other halls can rename or delete this city while this chunk is unloaded.
    public @Nullable City getCity() {
        if (!(level instanceof ServerLevel server) || registeredCity == null) return null;
        City city = CityManager.getCity(server, registeredCity);
        if (city == null) {
            registeredCity = null;
            setChanged();
        }
        return city;
    }

    public void createCity(String name) {
        if (!(level instanceof ServerLevel server) || getCity() != null) return;
        UUID id = UUID.randomUUID();
        CityManager.createCityWithUUID(server, name, GlobalPos.of(server.dimension(), worldPosition), id);
        registerToCity(id);
    }

    public void unregisterTownHall() {
        if (!(level instanceof ServerLevel server)) return;
        CityManager.removeTownHall(server, getCity(), GlobalPos.of(server.dimension(), worldPosition));
        registeredCity = null;
        setChanged();
    }

    public void destroyCity() {
        if (level instanceof ServerLevel server && getCity() != null) {
            CityManager.deleteCity(server, registeredCity);
            registeredCity = null;
            setChanged();
        }
    }

    public void setCityName(String name) {
        if (level instanceof ServerLevel server && getCity() != null) {
            CityManager.renameCity(server, registeredCity, name);
        }
    }

    public void openDrawers(){
        playerInMenuScreen = true;
    }
    public void closeDrawers(){
        playerInMenuScreen = false;
    }
    public boolean shouldOpenDrawers(){
        return playerInMenuScreen;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        if(this.registeredCity != null) {
            tag.putUUID("registeredCity", registeredCity);
        }
        super.saveAdditional(tag, registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        registeredCity = tag.hasUUID("registeredCity") ? tag.getUUID("registeredCity") : null;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {

    }
    protected <E extends TownHallBlockEntity> PlayState deployAnimController(final AnimationState<E> state) {
        if(shouldOpenDrawers()){
            return state.setAndContinue(OPEN_LEFT_DRAWER);
        } else {
            return state.setAndContinue(CLOSE_LEFT_DRAWER);
        }
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return CACHE;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("menu.civilfrontiercore.town_hall");
    }

    @Override
    public @org.jetbrains.annotations.Nullable AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
        return new TownHallMenu(containerId,playerInventory,this);
    }
}
