package net.shadowtek.civilfrontiercore.neoforge.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.shadowtek.civilfrontiercore.neoforge.network.c2s.TownHallAction;
import net.shadowtek.civilfrontiercore.neoforge.network.s2c.UpdateTownHallMenuData;
import net.shadowtek.civilfrontiercore.neoforge.network.s2c.ZoningData;

public class NetworkHandler {
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("4");
        registrar.playToClient(ZoningData.TYPE, ZoningData.CODEC, ZoningData::handle);

        registrar.playToServer(
                TownHallAction.TYPE,
                TownHallAction.STREAM_CODEC,
                TownHallAction::handle
        );

        registrar.playToClient(
                UpdateTownHallMenuData.TYPE,
                UpdateTownHallMenuData.STREAM_CODEC,
                UpdateTownHallMenuData::handle
        );
    }
}
