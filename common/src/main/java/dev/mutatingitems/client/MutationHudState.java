package dev.mutatingitems.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * Client-side countdown until the next inventory mutation (synced from server).
 */
@Environment(EnvType.CLIENT)
public final class MutationHudState {
    private static int ticksRemaining = -1;

    private MutationHudState() {
    }

    public static void setTicksRemainingFromNetwork(int ticks) {
        ticksRemaining = ticks;
    }

    public static void clear() {
        ticksRemaining = -1;
    }

    public static boolean shouldDraw() {
        return ticksRemaining >= 0;
    }

    public static int getTicksRemaining() {
        return ticksRemaining;
    }
}
