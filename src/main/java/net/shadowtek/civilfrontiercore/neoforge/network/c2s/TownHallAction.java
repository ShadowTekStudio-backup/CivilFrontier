package net.shadowtek.civilfrontiercore.neoforge.network.c2s;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;
import net.shadowtek.civilfrontiercore.neoforge.client.menu.TownHallMenu;

import javax.annotation.Nullable;
import java.util.UUID;

public record TownHallAction(int containerId, Action action, @Nullable UUID expectedCity, String name)
        implements CustomPacketPayload {
    public enum Action { CREATE, RENAME, DELETE }
    public static final int MAX_NAME = 32;
    public static final Type<TownHallAction> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath(CivilFrontierCoreMod.MOD_ID, "town_hall_action"));
    public static final StreamCodec<FriendlyByteBuf, TownHallAction> STREAM_CODEC = StreamCodec.of(
            (buf, request) -> {
                buf.writeVarInt(request.containerId);
                buf.writeEnum(request.action);
                buf.writeNullable(request.expectedCity, (out, id) -> out.writeUUID(id));
                buf.writeUtf(request.name, MAX_NAME);
            },
            buf -> new TownHallAction(buf.readVarInt(), buf.readEnum(Action.class),
                    buf.readNullable(in -> in.readUUID()), buf.readUtf(MAX_NAME)));

    @Override
    public Type<TownHallAction> type() {
        return TYPE;
    }

    public static void handle(TownHallAction request, IPayloadContext context) {
        if (context.player() instanceof ServerPlayer player
                && player.containerMenu instanceof TownHallMenu menu
                && menu.containerId == request.containerId && menu.stillValid(player)) {
            menu.applyAction(request);
        }
    }
}
