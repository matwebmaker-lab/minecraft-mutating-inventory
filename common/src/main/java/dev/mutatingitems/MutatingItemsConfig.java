package dev.mutatingitems;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.architectury.platform.Platform;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public final class MutatingItemsConfig {
    public static final MutatingItemsConfig INSTANCE = new MutatingItemsConfig();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final String FILE_NAME = "mutatingitems.json";

    public double mutationIntervalSeconds = 30.0;
    public boolean hotbarOnly = false;
    public boolean mutateOffHand = false;
    public boolean enableVisualFeedback = true;
    public boolean respectCreative = true;
    public boolean randomizeStackSize = false;
    /** HUD timer (top-right) synced from server. */
    public boolean showMutationCountdown = true;
    public List<String> itemBlacklist = new ArrayList<>();

    private MutatingItemsConfig() {
    }

    public static Path configPath() {
        return Platform.getConfigFolder().resolve(FILE_NAME);
    }

    public static void loadOrCreate() {
        Path path = configPath();
        if (!Files.isRegularFile(path)) {
            INSTANCE.applyDefaults();
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(path)) {
            JsonObject o = JsonParser.parseReader(reader).getAsJsonObject();
            if (!o.has("showMutationCountdown")) {
                o.addProperty("showMutationCountdown", true);
            }
            MutatingItemsConfig loaded = GSON.fromJson(o, MutatingItemsConfig.class);
            if (loaded == null) {
                INSTANCE.applyDefaults();
            } else {
                copyFrom(loaded);
            }
            validate();
        } catch (IOException e) {
            MutatingItems.LOGGER.error("Failed to load config, using defaults", e);
            INSTANCE.applyDefaults();
        }
    }

    private void applyDefaults() {
        mutationIntervalSeconds = 30.0;
        hotbarOnly = false;
        mutateOffHand = false;
        enableVisualFeedback = true;
        respectCreative = true;
        randomizeStackSize = false;
        showMutationCountdown = true;
        itemBlacklist = new ArrayList<>();
    }

    private static void copyFrom(MutatingItemsConfig loaded) {
        INSTANCE.mutationIntervalSeconds = loaded.mutationIntervalSeconds;
        INSTANCE.hotbarOnly = loaded.hotbarOnly;
        INSTANCE.mutateOffHand = loaded.mutateOffHand;
        INSTANCE.enableVisualFeedback = loaded.enableVisualFeedback;
        INSTANCE.respectCreative = loaded.respectCreative;
        INSTANCE.randomizeStackSize = loaded.randomizeStackSize;
        INSTANCE.showMutationCountdown = loaded.showMutationCountdown;
        INSTANCE.itemBlacklist = loaded.itemBlacklist != null ? new ArrayList<>(loaded.itemBlacklist) : new ArrayList<>();
    }

    private static void validate() {
        if (INSTANCE.mutationIntervalSeconds <= 0) {
            INSTANCE.mutationIntervalSeconds = 30.0;
        }
        if (INSTANCE.itemBlacklist == null) {
            INSTANCE.itemBlacklist = new ArrayList<>();
        }
    }

    public static void save() {
        validate();
        Path path = configPath();
        try {
            Files.createDirectories(path.getParent());
            try (Writer writer = Files.newBufferedWriter(path)) {
                GSON.toJson(INSTANCE, writer);
            }
        } catch (IOException e) {
            MutatingItems.LOGGER.error("Failed to save config", e);
        }
    }

    public Set<ResourceLocation> blacklistAsLocations() {
        Set<ResourceLocation> set = new LinkedHashSet<>();
        for (String s : DEFAULT_BLACKLIST) {
            try {
                set.add(ResourceLocation.parse(s));
            } catch (Exception e) {
                MutatingItems.LOGGER.warn("Invalid default blacklist entry: {}", s);
            }
        }
        for (String entry : itemBlacklist) {
            try {
                set.add(ResourceLocation.parse(entry));
            } catch (Exception e) {
                MutatingItems.LOGGER.warn("Skipping invalid blacklist entry: {}", entry);
            }
        }
        return set;
    }

    private static final List<String> DEFAULT_BLACKLIST = List.of(
            "minecraft:air",
            "minecraft:barrier",
            "minecraft:command_block",
            "minecraft:chain_command_block",
            "minecraft:repeating_command_block",
            "minecraft:structure_void",
            "minecraft:jigsaw",
            "minecraft:light",
            "minecraft:bedrock"
    );
}
