package com.payangar.epicfightcompat.compat.simplyswords;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.simplyswords.patch.SkeletonMinionPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Skeleton;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.event.types.registry.RegisterPatchedRenderersEvent;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.api.event.types.registry.EntityPatchRegistryEvent;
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
    @SuppressWarnings({"deprecation", "removal"})
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        skeletonMinion().ifPresent(
                entityType -> event.getTypeEntry().put(entityType, entity -> new SkeletonMinionPatch((Skeleton) entity)));
    }

    @Override
    public void registerArmatures() {
        skeletonMinion().ifPresent(entityType -> Armatures.registerEntityTypeArmature(entityType, Armatures.SKELETON));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(RegisterPatchedRenderersEvent.AddEntity event) {
        skeletonMinion().ifPresent(minion -> event.addPatchedEntityRenderer(minion,
                entityType -> new PHumanoidRenderer<>(Meshes.SKELETON, event.getContext(), entityType)));
    }

    /** Looked up by id because the minion only exists since Simply Swords 1.70. */
    private static Optional<EntityType<?>> skeletonMinion() {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath(MOD_ID, "skeleton_minion"));
    }
}
