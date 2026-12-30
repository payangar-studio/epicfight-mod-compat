package com.payangar.epicfightcompat.compat.simplyswords;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.simplyswords.patch.SkeletonMinionPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;
import yesman.epicfight.gameasset.Armatures;

import java.util.Optional;

public final class SimplySwordsModule implements CompatModule {
    private static final String MOD_ID = "simplyswords";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void registerAttributes(EntityAttributeModificationEvent event) {
        skeletonMinion().ifPresent(
                entityType -> EpicFightAttributeHelper.humanoid((EntityType<? extends LivingEntity>) entityType, event));
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        skeletonMinion().ifPresent(
                entityType -> EpicFightPatchHelper.registerEntityPatch(event, entityType, SkeletonMinionPatch::new));
    }

    @Override
    public void registerArmatures() {
        skeletonMinion().ifPresent(entityType -> Armatures.registerEntityTypeArmature(entityType, Armatures.SKELETON));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        skeletonMinion().ifPresent(minion -> event.addPatchedEntityRenderer(minion,
                entityType -> new PHumanoidRenderer<>(Meshes.SKELETON, event.getContext(), entityType)));
    }

    /** Looked up by id because the minion only exists since Simply Swords 1.70. */
    private static Optional<EntityType<?>> skeletonMinion() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath(MOD_ID, "skeleton_minion"));
    }
}
