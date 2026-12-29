package net.shadowtek.civilfrontiercore.neoforge.network.s2c;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenu;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenuData;

public record UpdateTownHallMenuData(int containerId, TownHallMenuData data, boolean reply)
        implements CustomPacketPayload {
    public static final Type<UpdateTownHallMenuData> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CivilFrontierCoreMod.MOD_ID, "town_hall_snapshot"));
    public static final StreamCodec<FriendlyByteBuf, UpdateTownHallMenuData> STREAM_CODEC = StreamCodec.of(
            (buf, update) -> {
                buf.writeVarInt(update.containerId);
                update.data.write(buf);
                buf.writeBoolean(update.reply);
            },
            buf -> new UpdateTownHallMenuData(buf.readVarInt(), TownHallMenuData.read(buf), buf.readBoolean()));

    @Override
    public Type<UpdateTownHallMenuData> type() {
        return TYPE;
    }

    public static void handle(UpdateTownHallMenuData update, IPayloadContext context) {
        if (context.player().containerMenu instanceof TownHallMenu menu && menu.containerId == update.containerId) {
            menu.receive(update);
        }
    }
}
