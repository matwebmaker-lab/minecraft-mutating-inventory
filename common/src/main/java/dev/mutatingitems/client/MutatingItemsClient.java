package dev.mutatingitems.client;

import dev.architectury.event.events.client.ClientGuiEvent;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class MutatingItemsClient {
    private MutatingItemsClient() {
    }

    public static void init() {
        ClientGuiEvent.RENDER_HUD.register(MutationHudRenderer::render);
    }
}
