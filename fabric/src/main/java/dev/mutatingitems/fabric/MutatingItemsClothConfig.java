package dev.mutatingitems.fabric;

import dev.mutatingitems.MutationService;
import dev.mutatingitems.MutatingItemsConfig;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class MutatingItemsClothConfig {
    private MutatingItemsClothConfig() {
    }

    public static Screen create(Screen parent) {
        MutatingItemsConfig c = MutatingItemsConfig.INSTANCE;
        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.translatable("mutatingitems.config.title"))
                .setSavingRunnable(() -> {
                    MutatingItemsConfig.save();
                    MutationService.invalidateItemCache();
                });
        ConfigEntryBuilder entry = ConfigEntryBuilder.create();
        ConfigCategory general = builder.getOrCreateCategory(Component.translatable("mutatingitems.config.category.general"));

        general.addEntry(entry.startDoubleField(Component.translatable("mutatingitems.config.mutationIntervalSeconds"), c.mutationIntervalSeconds)
                .setDefaultValue(30.0)
                .setMin(0.05)
                .setSaveConsumer(v -> c.mutationIntervalSeconds = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.hotbarOnly"), c.hotbarOnly)
                .setDefaultValue(false)
                .setSaveConsumer(v -> c.hotbarOnly = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.mutateOffHand"), c.mutateOffHand)
                .setDefaultValue(false)
                .setSaveConsumer(v -> c.mutateOffHand = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.enableVisualFeedback"), c.enableVisualFeedback)
                .setDefaultValue(true)
                .setSaveConsumer(v -> c.enableVisualFeedback = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.respectCreative"), c.respectCreative)
                .setDefaultValue(true)
                .setSaveConsumer(v -> c.respectCreative = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.randomizeStackSize"), c.randomizeStackSize)
                .setDefaultValue(false)
                .setSaveConsumer(v -> c.randomizeStackSize = v)
                .build());

        general.addEntry(entry.startBooleanToggle(Component.translatable("mutatingitems.config.showMutationCountdown"), c.showMutationCountdown)
                .setDefaultValue(true)
                .setSaveConsumer(v -> c.showMutationCountdown = v)
                .build());

        general.addEntry(entry.startStrList(Component.translatable("mutatingitems.config.itemBlacklist"), c.itemBlacklist)
                .setDefaultValue(java.util.List.of())
                .setSaveConsumer(v -> c.itemBlacklist = new java.util.ArrayList<>(v))
                .build());

        return builder.build();
    }
}
