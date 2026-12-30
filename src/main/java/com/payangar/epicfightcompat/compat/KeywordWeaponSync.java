package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.data.reloader.ItemCapabilityReloadListener;
import yesman.epicfight.network.EpicFightNetworkManager;
import yesman.epicfight.network.server.SPDatapackSync;
import yesman.epicfight.world.capabilities.item.ItemKeywordReloadListener;
import yesman.epicfight.world.capabilities.item.WeaponTypeReloadListener;

import java.util.List;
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
    private static List<CompoundTag> weapons = List.of();

    private KeywordWeaponSync() {}

    // Last, so that Epic Fight has loaded its own data.
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener((ResourceManagerReloadListener) manager -> weapons = findWeapons());
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        SPDatapackSync packet = new SPDatapackSync(weapons.size(), SPDatapackSync.Type.WEAPON);
        weapons.forEach(packet::write);
        List<ServerPlayer> players = event.getPlayer() != null
                ? List.of(event.getPlayer()) : event.getPlayerList().getPlayers();
        players.stream()
                .filter(player -> !player.server.isSingleplayerOwner(player.getGameProfile()))
                .forEach(player -> EpicFightNetworkManager.sendToPlayer(packet, player));
    }

    private static List<CompoundTag> findWeapons() {
        Set<Integer> explicit = Stream.concat(
                ItemCapabilityReloadListener.getWeaponDataStream(),
                ItemCapabilityReloadListener.getArmorDataStream()
        ).map(tag -> tag.getInt("id")).collect(Collectors.toSet());

        return BuiltInRegistries.ITEM.stream()
                .filter(item -> !(item instanceof BlockItem) && !explicit.contains(Item.getId(item)))
                .flatMap(KeywordWeaponSync::describe)
                .toList();
    }

    /** Same choice as Epic Fight: the first type with a matching pattern. */
    private static Stream<CompoundTag> describe(Item item) {
        String name = BuiltInRegistries.ITEM.getKey(item).toString();
        return ItemKeywordReloadListener.getRegexes().entrySet().stream()
                .filter(entry -> entry.getValue().matchesAny(name) && WeaponTypeReloadListener.get(entry.getKey()) != null)
                .limit(1)
                .map(entry -> toTag(item, entry.getKey()));
    }

    private static CompoundTag toTag(Item item, ResourceLocation type) {
        CompoundTag tag = new CompoundTag();
        tag.putInt("id", Item.getId(item));
        tag.putString("type", type.toString());
        return tag;
    }
}
