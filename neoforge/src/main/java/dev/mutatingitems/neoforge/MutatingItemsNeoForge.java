package dev.mutatingitems.neoforge;

import dev.mutatingitems.MutatingItems;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(MutatingItems.MOD_ID)
public class MutatingItemsNeoForge {
    @SuppressWarnings("unused")
    public MutatingItemsNeoForge(IEventBus modEventBus) {
        MutatingItems.init();
    }
}
