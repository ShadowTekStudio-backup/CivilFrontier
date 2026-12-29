package net.shadowtek.civilfrontiercore.neoforge.client.menu;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.shadowtek.civilfrontiercore.city.City;

import java.util.UUID;
import javax.annotation.Nullable;

public record TownHallMenuData(@Nullable UUID cityId, BlockPos cityCentre, String cityName,
                               int townHallCount, int plots, String founderName, boolean canManageCity) {
    public static final TownHallMenuData EMPTY = new TownHallMenuData(null, BlockPos.ZERO, "", 0, 0, "", false);

    public boolean registered() {
        return cityId != null;
    }

    public static TownHallMenuData from(@Nullable City city, UUID viewerId) {
        return city == null ? EMPTY : new TownHallMenuData(city.getCityID(), city.getCityCentre().pos(),
                city.getCityName(), city.getTownHalls().size(), city.getPlots().size(),
                city.getFounderName(), city.isFounder(viewerId));
    }

    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(registered());
        if (registered()) {
            buf.writeUUID(cityId);
            buf.writeBlockPos(cityCentre);
            buf.writeUtf(cityName);
            buf.writeVarInt(townHallCount);
            buf.writeVarInt(plots);
            buf.writeUtf(founderName);
            buf.writeBoolean(canManageCity);
        }
    }

    public static TownHallMenuData read(FriendlyByteBuf buf) {
        if (!buf.readBoolean()) return EMPTY;
        return new TownHallMenuData(buf.readUUID(), buf.readBlockPos(), buf.readUtf(),
                buf.readVarInt(), buf.readVarInt(), buf.readUtf(), buf.readBoolean());
    }
}
