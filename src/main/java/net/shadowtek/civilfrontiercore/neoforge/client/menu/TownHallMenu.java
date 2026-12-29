package net.shadowtek.civilfrontiercore.neoforge.client.menu;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import net.shadowtek.civilfrontiercore.neoforge.block.entity.TownHallBlockEntity;
import net.shadowtek.civilfrontiercore.neoforge.init.BlockInit;
import net.shadowtek.civilfrontiercore.neoforge.init.MenuTypesInit;
import net.shadowtek.civilfrontiercore.neoforge.network.c2s.TownHallAction;
import net.shadowtek.civilfrontiercore.neoforge.network.s2c.UpdateTownHallMenuData;

import java.util.Objects;

public class TownHallMenu extends AbstractContainerMenu {
    private final Player viewer;
    private final TownHallBlockEntity hall;
    private final ContainerLevelAccess access;
    private TownHallMenuData data;
    private boolean pending;

    public TownHallMenu(int id, Inventory inventory, TownHallBlockEntity hall) {
        super(MenuTypesInit.TOWN_HALL_MENU.get(), id);
        this.viewer = inventory.player;
        this.hall = hall;
        data = TownHallMenuData.from(hall.getCity(), viewer.getUUID());
        this.access = ContainerLevelAccess.create(viewer.level(), hall.getBlockPos());
    }

    // Client menus need only the opening snapshot, even if the chunk isn't ready.
    public TownHallMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        super(MenuTypesInit.TOWN_HALL_MENU.get(), id);
        viewer = inventory.player;
        hall = null;
        access = ContainerLevelAccess.NULL;
        data = TownHallMenuData.read(buf);
    }

    public TownHallMenuData data() {
        return data;
    }

    public boolean pending() {
        return pending;
    }

    public void request(TownHallAction.Action action, String name) {
        if (!viewer.level().isClientSide() || pending || data == null) return;
        pending = true;
        PacketDistributor.sendToServer(new TownHallAction(containerId, action, data.cityId(), name));
    }

    public void receive(UpdateTownHallMenuData update) {
        data = update.data();
        if (update.reply()) pending = false;
    }

    public void applyAction(TownHallAction request) {
        if (!(viewer instanceof ServerPlayer player)) return;
        var city = hall.getCity();
        String name = request.name().strip();
        boolean validName = !name.isBlank() && name.length() <= TownHallAction.MAX_NAME
                && name.chars().noneMatch(Character::isISOControl);
        if (Objects.equals(request.expectedCity(), city == null ? null : city.getCityID())) {
            switch (request.action()) {
                case CREATE -> {
                    if (city == null && validName) hall.createCity(player, name);
                }
                case RENAME -> {
                    if (city != null && validName) hall.setCityName(player, name);
                }
                case DELETE -> {
                    if (city != null) hall.destroyCity(player);
                }
            }
        }
        // Even a rejected or unchanged action must release the client's pending state.
        sync(player, true);
    }

    private void sync(ServerPlayer player, boolean reply) {
        TownHallMenuData current = TownHallMenuData.from(hall.getCity(), player.getUUID());
        if (reply || !current.equals(data)) {
            data = current;
            PacketDistributor.sendToPlayer(player, new UpdateTownHallMenuData(containerId, current, reply));
        }
    }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (viewer instanceof ServerPlayer player && player.containerMenu == this && stillValid(player)) {
            sync(player, false);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(access, player, BlockInit.TOWN_HALL.get())
                && (hall == null || player.level().getBlockEntity(hall.getBlockPos()) == hall);
    }
}
