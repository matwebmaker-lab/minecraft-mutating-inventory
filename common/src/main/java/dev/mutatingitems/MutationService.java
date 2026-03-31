package dev.mutatingitems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public final class MutationService {
    private static List<Item> cachedEligibleItems = List.of();

    private MutationService() {
    }

    public static void invalidateItemCache() {
        cachedEligibleItems = List.of();
    }

    private static List<Item> getEligibleItems(MinecraftServer server) {
        if (!cachedEligibleItems.isEmpty()) {
            return cachedEligibleItems;
        }
        Set<net.minecraft.resources.ResourceLocation> blocked = MutatingItemsConfig.INSTANCE.blacklistAsLocations();
        cachedEligibleItems = BuiltInRegistries.ITEM.stream()
                .filter(item -> item != Items.AIR)
                .filter(item -> !blocked.contains(BuiltInRegistries.ITEM.getKey(item)))
                .collect(Collectors.toCollection(ArrayList::new));
        if (cachedEligibleItems.isEmpty()) {
            cachedEligibleItems = List.of(Items.STICK);
            MutatingItems.LOGGER.warn("No eligible items for mutation after blacklist; falling back to stick only.");
        }
        return cachedEligibleItems;
    }

    public static void mutateAllPlayers(MinecraftServer server) {
        MutatingItemsConfig cfg = MutatingItemsConfig.INSTANCE;
        List<Item> pool = getEligibleItems(server);
        RandomSource random = server.overworld().getRandom();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (cfg.respectCreative && player.isCreative()) {
                continue;
            }
            mutatePlayerInventory(player, pool, random, cfg);
        }
    }

    private static void mutatePlayerInventory(ServerPlayer player, List<Item> pool, RandomSource random, MutatingItemsConfig cfg) {
        Inventory inv = player.getInventory();
        List<Integer> slots = new ArrayList<>();
        if (cfg.hotbarOnly) {
            for (int i = 0; i < 9; i++) {
                slots.add(i);
            }
        } else {
            for (int i = 0; i < 36; i++) {
                slots.add(i);
            }
        }
        if (cfg.mutateOffHand) {
            slots.add(Inventory.SLOT_OFFHAND);
        }
        boolean any = false;
        for (int slot : slots) {
            if (slot < 0 || slot >= inv.getContainerSize()) {
                continue;
            }
            Item item = pool.get(random.nextInt(pool.size()));
            int count = stackSizeFor(item, random, cfg);
            inv.setItem(slot, new ItemStack(item, count));
            any = true;
        }
        if (any && cfg.enableVisualFeedback) {
            MutatingItemsNet.sendMutationFeedback(player);
        }
    }

    private static int stackSizeFor(Item item, RandomSource random, MutatingItemsConfig cfg) {
        if (!cfg.randomizeStackSize) {
            return 1;
        }
        int max = item.getDefaultInstance().getMaxStackSize();
        if (max <= 1) {
            return 1;
        }
        return 1 + random.nextInt(max);
    }
}
