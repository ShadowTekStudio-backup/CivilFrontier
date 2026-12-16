package net.shadowtek.civilfrontiercore.neoforge.init;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.shadowtek.civilfrontiercore.CivilFrontierCoreMod;

public class ItemInit {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(CivilFrontierCoreMod.MOD_ID);



    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
