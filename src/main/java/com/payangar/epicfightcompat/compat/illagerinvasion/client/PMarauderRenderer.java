package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import fuzs.illagerinvasion.world.entity.monster.Marauder;
import net.minecraft.client.model.IllagerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.entity.PIllagerRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.MobPatch;

/**
 * Marauder uses the vanilla {@link IllagerModel} with no decorative geometry, so
 * only its hatchet needs care: see {@link HatchetLayer}.
 */
public class PMarauderRenderer extends PIllagerRenderer<Marauder, MobPatch<Marauder>> {
    public PMarauderRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addPatchedLayerAlways(ItemInHandLayer.class, new HatchetLayer());
    }

    /**
     * Hides the hatchet once thrown, until the Marauder aims again. The throw is the
     * trident's, which moves the item away from the hand.
     */
    private static final class HatchetLayer extends PatchedItemInHandLayer<Marauder, MobPatch<Marauder>, IllagerModel<Marauder>> {
        @Override
        protected void renderLayer(MobPatch<Marauder> entitypatch, Marauder marauder,
                                   RenderLayer<Marauder, IllagerModel<Marauder>> vanillaLayer, PoseStack poseStack,
                                   MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses, float bob, float yRot,
                                   float xRot, float partialTicks) {
            if (marauder.isAggressive() && !marauder.isUsingItem()) {
                return;
            }
            super.renderLayer(entitypatch, marauder, vanillaLayer, poseStack, buffer, packedLight, poses, bob, yRot, xRot, partialTicks);
        }
    }
}
