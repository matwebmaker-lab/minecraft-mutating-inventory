package dev.mutatingitems.fabric;

import dev.mutatingitems.MutatingItems;
import net.fabricmc.api.ModInitializer;

public class MutatingItemsFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        MutatingItems.init();
    }
}
