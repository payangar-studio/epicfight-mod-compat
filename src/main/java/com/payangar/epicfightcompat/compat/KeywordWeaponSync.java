package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.util.profiling.InactiveProfiler;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.data.reloader.ItemCapabilityReloadListener;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPDatapackSync;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.item.ItemKeywordReloadListener;
import yesman.epicfight.world.capabilities.item.WeaponTypeReloadListener;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * Epic Fight sends the {@code item_keyword} patterns to the clients of a dedicated
 * server, but the clients drop them: they check for the wrong packet type. A weapon
 * known only by its name is then of another type for the client. This sends those
 * weapons one by one, the way explicit files are, which the clients do read.
 */
@Mod.EventBusSubscriber(modid = EpicFightCompat.MOD_ID)
public final class KeywordWeaponSync {
    /** What the server found by name, as the data of an explicit file. */
    private static final Map<Item, CompoundTag> WEAPONS = new HashMap<>();
    /** Epic Fight keeps the type of these items through a reload, whatever the patterns become. */
    private static Set<Item> settled = Set.of();

    private KeywordWeaponSync() {}

    // Before Epic Fight loads its own data.
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void beforeEpicFight(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) manager -> settled = BuiltInRegistries.ITEM.stream()
                .filter(item -> new ItemStack(item).getCapability(EpicFightCapabilities.CAPABILITY_ITEM).isPresent())
                .collect(Collectors.toSet()));
    }

    // Once it has.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void afterEpicFight(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) manager -> findWeapons());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        SPDatapackSync packet = new SPDatapackSync(WEAPONS.size(), SPDatapackSync.Type.WEAPON);
        WEAPONS.values().forEach(packet::write);
        List<ServerPlayer> players = event.getPlayer() != null
                ? List.of(event.getPlayer()) : event.getPlayerList().getPlayers();
        players.stream()
                .filter(player -> !player.server.isSingleplayerOwner(player.getGameProfile()))
                .forEach(player -> EpicFightNetworkManager.sendToPlayer(packet, player));
    }

    private static void findWeapons() {
        Set<Integer> explicit = Stream.concat(
                ItemCapabilityReloadListener.getWeaponDataStream(),
                ItemCapabilityReloadListener.getArmorDataStream()
        ).map(tag -> tag.getInt("id")).collect(Collectors.toSet());

        for (Item item : BuiltInRegistries.ITEM) {
            if (explicit.contains(Item.getId(item))) {
                WEAPONS.remove(item);
            } else if (!settled.contains(item)) {
                WEAPONS.remove(item);
                findType(item).ifPresent(type -> WEAPONS.put(item, toTag(item, type)));
            }
        }
    }

    /** Same choice as Epic Fight: the first type with a matching pattern. */
    private static Optional<ResourceLocation> findType(Item item) {
        if (item instanceof BlockItem) {
            return Optional.empty();
        }
        String name = BuiltInRegistries.ITEM.getKey(item).toString();
        return ItemKeywordReloadListener.getRegexes().entrySet().stream()
                .filter(entry -> entry.getValue().matchesAny(name))
                .map(Map.Entry::getKey)
                .filter(type -> WeaponTypeReloadListener.get(type) != null)
                .findFirst();
    }

    private static CompoundTag toTag(Item item, ResourceLocation type) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", Item.getId(item));
        tag.putString("type", type.toString());
        return tag;
    }

    /**
     * When the player leaves, Epic Fight forgets the weapons of the server but not the
     * data they came from, and would apply it again on the next server.
     */
    @Mod.EventBusSubscriber(modid = EpicFightCompat.MOD_ID, value = Dist.CLIENT)
    public static final class Client {
        private Client() {}

        @SubscribeEvent
        public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            if (event.getPlayer() != null) {
                new ReceivedData().clear();
            }
        }
    }

    /** Reaches the private data of Epic Fight, which it empties before each load. */
    private static final class ReceivedData extends ItemCapabilityReloadListener {
        private void clear() {
            this.prepare(ResourceManager.Empty.INSTANCE, InactiveProfiler.INSTANCE);
        }
    }
}
