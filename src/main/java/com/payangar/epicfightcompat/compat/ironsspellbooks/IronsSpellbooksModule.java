package com.payangar.epicfightcompat.compat.ironsspellbooks;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedSkeletonPatch;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedVexPatch;
import com.payangar.epicfightcompat.compat.ironsspellbooks.patch.SummonedZombiePatch;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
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

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.humanoid(EntityRegistry.SUMMONED_ZOMBIE.get(), event);
        EpicFightAttributeHelper.humanoid(EntityRegistry.SUMMONED_SKELETON.get(), event);
        EpicFightAttributeHelper.common(EntityRegistry.SUMMONED_VEX.get(), event);
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        EpicFightPatchHelper.registerEntityPatch(event, EntityRegistry.SUMMONED_ZOMBIE.get(), SummonedZombiePatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, EntityRegistry.SUMMONED_SKELETON.get(), SummonedSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, EntityRegistry.SUMMONED_VEX.get(), SummonedVexPatch::new);
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_ZOMBIE.get(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_SKELETON.get(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(EntityRegistry.SUMMONED_VEX.get(), Armatures.VEX);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_ZOMBIE.get(),
                entityType -> new PHumanoidRenderer<>(Meshes.BIPED_OLD_TEX, event.getContext(), entityType));
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_SKELETON.get(),
                entityType -> new PHumanoidRenderer<>(Meshes.SKELETON, event.getContext(), entityType));
        event.addPatchedEntityRenderer(EntityRegistry.SUMMONED_VEX.get(),
                entityType -> new PVexRenderer(event.getContext(), entityType));
    }
}
