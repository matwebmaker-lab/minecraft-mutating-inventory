package dev.mutatingitems;

import dev.architectury.event.events.common.PlayerEvent;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.storage.LevelResource;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Shows an English explanation the first time a player joins this world with the mod installed.
 */
public final class WelcomeOnFirstJoin {
    private static final String FILENAME = "mutatingitems_first_join_uuids.txt";

    private WelcomeOnFirstJoin() {
    }

    public static void register() {
        PlayerEvent.PLAYER_JOIN.register(player -> player.server.execute(() -> onJoin(player)));
    }

    private static void onJoin(ServerPlayer player) {
        MinecraftServer server = player.server;
        Path path = server.getWorldPath(LevelResource.ROOT).resolve(FILENAME);
        Set<UUID> seen = readUuids(path);
        UUID id = player.getUUID();
        if (seen.contains(id)) {
            return;
        }
        seen.add(id);
        writeUuids(path, seen);

        player.connection.send(new ClientboundSetTitlesAnimationPacket(10, 70, 20));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal("Mutating Items").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD)));
        player.connection.send(new ClientboundSetSubtitleTextPacket(
                Component.literal("Your inventory items change over time — details in chat below.")
                        .withStyle(ChatFormatting.GRAY)));

        sendLine(player, "");
        sendLine(player, "=== Mutating Items (how it works) ===");
        sendLine(player, "Every so often, items in your inventory are replaced with random items from the game.");
        sendLine(player, "By default this affects your main inventory (hotbar + storage). You can limit it to only the hotbar, include your off-hand, or turn off particle/sound feedback in the config.");
        sendLine(player, "Creative mode players are skipped by default so building is not disrupted.");
        sendLine(player, "Edit config/mutatingitems.json in your game folder (or use Mod Menu on Fabric) to change the timer, modes, and item blacklist.");
        sendLine(player, "=====================================");
        sendLine(player, "");
    }

    private static void sendLine(ServerPlayer player, String text) {
        player.sendSystemMessage(Component.literal(text));
    }

    private static Set<UUID> readUuids(Path path) {
        Set<UUID> set = new HashSet<>();
        if (!Files.isRegularFile(path)) {
            return set;
        }
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue;
                }
                try {
                    set.add(UUID.fromString(line));
                } catch (IllegalArgumentException e) {
                    MutatingItems.LOGGER.warn("Skipping invalid UUID line in {}: {}", path, line);
                }
            }
        } catch (IOException e) {
            MutatingItems.LOGGER.error("Could not read {}", path, e);
        }
        return set;
    }

    private static void writeUuids(Path path, Set<UUID> uuids) {
        try {
            Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
                for (UUID u : uuids) {
                    writer.write(u.toString());
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            MutatingItems.LOGGER.error("Could not write {}", path, e);
        }
    }
}
