package dev.mutatingitems;

import com.mojang.logging.LogUtils;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class MutatingItems {
    public static final String MOD_ID = "mutatingitems";
    public static final org.slf4j.Logger LOGGER = LogUtils.getLogger();

    /** -1 = not initialized yet; then counts down each server tick until 0 = mutate. */
    private static int ticksUntilNext = -1;

    private MutatingItems() {
    }

    public static void init() {
        MutatingItemsConfig.loadOrCreate();
        MutationService.invalidateItemCache();
        MutatingItemsNet.init();
        WelcomeOnFirstJoin.register();
        if (Platform.getEnvironment() == Env.CLIENT) {
            dev.mutatingitems.client.MutatingItemsClient.init();
        }
        LifecycleEvent.SERVER_STOPPING.register(server -> MutatingItemsConfig.save());
        TickEvent.SERVER_POST.register(MutatingItems::onServerTick);
    }

    private static void onServerTick(MinecraftServer server) {
        int intervalTicks = Math.max(1, (int) Math.round(MutatingItemsConfig.INSTANCE.mutationIntervalSeconds * 20.0));
        if (ticksUntilNext < 0) {
            ticksUntilNext = intervalTicks;
        } else if (ticksUntilNext > intervalTicks) {
            ticksUntilNext = intervalTicks;
        } else {
            ticksUntilNext--;
        }

        broadcastCountdown(server, ticksUntilNext);

        if (ticksUntilNext > 0) {
            return;
        }

        MutationService.mutateAllPlayers(server);
        ticksUntilNext = intervalTicks;
    }

    private static void broadcastCountdown(MinecraftServer server, int ticksRemaining) {
        int v = MutatingItemsConfig.INSTANCE.showMutationCountdown ? ticksRemaining : -1;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            MutatingItemsNet.sendCountdown(player, v);
        }
    }
}
