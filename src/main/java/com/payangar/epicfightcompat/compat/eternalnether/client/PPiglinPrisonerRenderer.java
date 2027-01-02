package com.payangar.epicfightcompat.compat.eternalnether.client;

import com.payangar.epicfightcompat.compat.eternalnether.PiglinPrisonerPatch;
import fuzs.eternalnether.world.entity.monster.piglin.PiglinPrisoner;
import net.minecraft.client.model.PiglinModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.client.model.Meshes;
import yesman.epicfight.client.mesh.PiglinMesh;
import yesman.epicfight.client.renderer.patched.entity.PHumanoidRenderer;

/**
 * Patched renderer for the Piglin Prisoner.
 *
 * <p>The Prisoner renderer extends {@code PiglinRenderer} with
 * {@code ModelLayers.PIGLIN}, so its texture is laid out on the standard
 * 64x64 piglin UV sheet. We ride stock {@link Meshes#PIGLIN} (paired with the
 * PIGLIN armature registered for this entity) so the UVs align cleanly.
 */
public class PPiglinPrisonerRenderer extends PHumanoidRenderer<PiglinPrisoner, PiglinPrisonerPatch,
        PiglinModel<PiglinPrisoner>, HumanoidMobRenderer<PiglinPrisoner, PiglinModel<PiglinPrisoner>>, PiglinMesh> {

    public PPiglinPrisonerRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(Meshes.PIGLIN, context, entityType);
    }
}
