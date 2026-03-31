package dev.mutatingitems;

import dev.architectury.networking.NetworkManager;
import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import io.netty.buffer.Unpooled;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;

public final class MutatingItemsNet {
    public static final ResourceLocation MUTATION_FEEDBACK = ResourceLocation.fromNamespaceAndPath(MutatingItems.MOD_ID, "mutation_feedback");
    public static final ResourceLocation COUNTDOWN = ResourceLocation.fromNamespaceAndPath(MutatingItems.MOD_ID, "countdown");

    private MutatingItemsNet() {
    }

    public static void init() {
        NetworkManager.registerReceiver(NetworkManager.Side.S2C, MUTATION_FEEDBACK, (buf, context) -> {
            context.queue(() -> handleFeedbackClient(context.getPlayer()));
        });
        if (Platform.getEnvironment() == Env.CLIENT) {
            NetworkManager.registerReceiver(NetworkManager.Side.S2C, COUNTDOWN, (buf, context) -> {
                int ticks = buf.readInt();
                context.queue(() -> dev.mutatingitems.client.MutationHudState.setTicksRemainingFromNetwork(ticks));
            });
        }
    }

    private static void handleFeedbackClient(Player player) {
        if (player == null) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        double x = player.getX();
        double y = player.getY() + 1.0;
        double z = player.getZ();
        var random = mc.level.random;
        for (int i = 0; i < 12; i++) {
            double ox = (random.nextDouble() - 0.5) * 0.9;
            double oy = random.nextDouble() * 0.6;
            double oz = (random.nextDouble() - 0.5) * 0.9;
            mc.level.addParticle(ParticleTypes.ENCHANT, x + ox, y + oy, z + oz, 0.0, 0.06, 0.0);
        }
        float pitch = 1.15f + random.nextFloat() * 0.15f;
        mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.ENCHANTMENT_TABLE_USE, pitch, 0.4f));
    }

    public static void sendMutationFeedback(ServerPlayer player) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        NetworkManager.sendToPlayer(player, MUTATION_FEEDBACK, buf);
    }

    public static void sendCountdown(ServerPlayer player, int ticksRemaining) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), player.registryAccess());
        buf.writeInt(ticksRemaining);
        NetworkManager.sendToPlayer(player, COUNTDOWN, buf);
    }
}
