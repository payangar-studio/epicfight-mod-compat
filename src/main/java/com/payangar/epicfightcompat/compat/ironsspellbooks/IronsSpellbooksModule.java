package com.payangar.epicfightcompat.compat.ironsspellbooks;

import com.payangar.epicfightcompat.EpicFightCompat;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedSkeletonPatch;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedVexPatch;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedZombiePatch;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.entity.monster.Vex;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.client.renderer.patched.entity.PVexRenderer;
import yesman.epicfight.gameasset.Armatures;

/**
 * Covers the summons that are plain vanilla mobs once summoned: zombie, skeleton
 * and vex. The Catacombs Zombie and the Magehunter Vindicator need nothing here:
 * they are created with the vanilla entity type, so Epic Fight already patches them.
 */
public final class IronsSpellbooksModule implements CompatModule {
    private static final String MOD_ID = "irons_spellbooks";
    private static final String RAPIER_ADDON_ID = "refm";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    /**
     * The rapier addon has files at the same paths, with a real rapier moveset. Between
     * two packs the last one wins, in an order each world saves, so ours stays out.
     */
    @Override
    public void registerDataPacks(AddPackFindersEvent event) {
        if (ModList.get().isLoaded(RAPIER_ADDON_ID)) {
            return;
        }
        event.addPackFinders(
                ResourceLocation.fromNamespaceAndPath(EpicFightCompat.MOD_ID, "packs/irons_spellbooks_rapiers"),
                PackType.SERVER_DATA, Component.literal("Epic Fight Compat: Iron's Spells rapiers"),
                PackSource.BUILT_IN, true, Pack.Position.BOTTOM);
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(EntityRegistry.SUMMONED_ZOMBIE.get(), event);
        EpicFightAttributeHelper.humanoid(EntityRegistry.SUMMONED_SKELETON.get(), event);
        EpicFightAttributeHelper.common(EntityRegistry.SUMMONED_VEX.get(), event);
    }

    @Override
    @SuppressWarnings({"deprecation", "removal"})
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        event.registerEntityPatch(EntityRegistry.SUMMONED_ZOMBIE.get(), SummonedZombiePatch::new);
        event.registerEntityPatch(EntityRegistry.SUMMONED_SKELETON.get(), SummonedSkeletonPatch::new);
        // VexPatch is bound to the vanilla Vex, which the typed registration rejects.
        event.getTypeEntry().put(EntityRegistry.SUMMONED_VEX.get(), entity -> new SummonedVexPatch((Vex) entity));
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_ZOMBIE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_SKELETON.get(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_VEX.get(), Armatures.VEX);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_ZOMBIE.get(),
                entityType -> new PHumanoidRenderer<>(Meshes.BIPED_OLD_TEX, event.getContext(), entityType));
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_SKELETON.get(),
                entityType -> new PHumanoidRenderer<>(Meshes.SKELETON, event.getContext(), entityType));
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_VEX.get(),
                entityType -> new PVexRenderer(event.getContext(), entityType));
    }
}
