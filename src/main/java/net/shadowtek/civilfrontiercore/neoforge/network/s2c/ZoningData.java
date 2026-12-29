package net.shadowtek.civilfrontiercore.neoforge.network.s2c;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.city.City;
import net.shadowtek.civilfrontiercore.city.CityManager;
import net.shadowtek.civilfrontiercore.city.plot.Plot;
import net.shadowtek.civilfrontiercore.city.plot.ZoneType;
import net.shadowtek.civilfrontiercore.neoforge.client.ZoningRenderer;
import net.shadowtek.civilfrontiercore.neoforge.init.DataComponentsInit;
import net.shadowtek.civilfrontiercore.neoforge.item.ZoningToolItem;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = CivilFrontierCoreMod.MOD_ID)
public record ZoningData(UUID cityId, String name, boolean exists, boolean first, boolean last,
                         List<Plot> plots) implements CustomPacketPayload {
    private static final int BATCH = 8192;
    public static final Type<ZoningData> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CivilFrontierCoreMod.MOD_ID, "zoning_data"));
    public static final StreamCodec<FriendlyByteBuf, ZoningData> CODEC = StreamCodec.of(
            (buf, data) -> {
                buf.writeUUID(data.cityId);
                buf.writeUtf(data.name);
                buf.writeBoolean(data.exists);
                buf.writeBoolean(data.first);
                buf.writeBoolean(data.last);
                buf.writeCollection(data.plots, (out, plot) -> {
                    out.writeBlockPos(plot.getCenter());
                    out.writeEnum(plot.type());
                });
            },
            buf -> new ZoningData(buf.readUUID(), buf.readUtf(), buf.readBoolean(), buf.readBoolean(),
                    buf.readBoolean(), buf.readList(in -> Plot.fromCentre(in.readBlockPos(), in.readEnum(ZoneType.class)))));

    @Override
    public Type<ZoningData> type() {
        return TYPE;
    }

    public static void handle(ZoningData data, IPayloadContext context) {
        ZoningRenderer.receive(data);
    }

    private record Sent(UUID id, String name, long revision) {}
    private static final Map<ServerPlayer, Sent> sent = new WeakHashMap<>();

    @SubscribeEvent
    public static void sync(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        ItemStack held = ZoningToolItem.heldBy(player);
        UUID id = held.get(DataComponentsInit.CITY_ID.get());
        if (id == null) {
            sent.remove(player);
            return;
        }
        City city = CityManager.getCity(player.serverLevel(), id);
        Sent current = city == null ? new Sent(id, "", -1)
                : new Sent(id, city.getCityName(), city.getPlotRevision());
        if (current.equals(sent.get(player))) return;
        sent.put(player, current);

        // Bound the size of individual packets while preserving the entire city's plot list.
        List<Plot> plots = city == null ? List.of() : new ArrayList<>(city.getPlots().values());
        int start = 0;
        do {
            int end = Math.min(start + BATCH, plots.size());
            PacketDistributor.sendToPlayer(player, new ZoningData(id, current.name(), city != null,
                    start == 0, end == plots.size(), plots.subList(start, end)));
            start = end;
        } while (start < plots.size());
    }
}
