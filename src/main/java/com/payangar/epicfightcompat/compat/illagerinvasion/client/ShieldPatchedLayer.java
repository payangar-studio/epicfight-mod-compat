package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.layers.EnergySwirlLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.PowerableMob;
import net.minecraft.world.entity.monster.SpellcasterIllager;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.EvokerPatch;

/**
 * Mirrors the mod's shield layers ({@link EnergySwirlLayer} subclasses): an
 * energy-swirl overlay that draws while the mob is "powered" (shielded). The mod
 * renders the swirl on its own model; we redraw it on an EF mesh so the overlay
 * tracks the patched skeleton instead of the original vanilla pose. The xOffset
 * oscillation matches the mod's {@code xOffset(partialAge)} function, whose speed
 * and amplitude are the same number: {@code sway}.
 */
public class ShieldPatchedLayer<E extends SpellcasterIllager & PowerableMob, M extends EntityModel<E>>
        extends PatchedLayer<E, EvokerPatch<E>, M, EnergySwirlLayer<E, M>> {

    private final ResourceLocation texture;
    private final float sway;
    private final AssetAccessor<? extends SkinnedMesh> mesh;

    public ShieldPatchedLayer(ResourceLocation texture, float sway, AssetAccessor<? extends SkinnedMesh> mesh) {
        this.texture = texture;
        this.sway = sway;
        this.mesh = mesh;
    }

    @Override
    protected void renderLayer(EvokerPatch<E> entitypatch, E entity, EnergySwirlLayer<E, M> vanillaLayer,
                                PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                                float bob, float yRot, float xRot, float partialTicks) {
        if (!entity.isPowered()) {
            return;
        }
        SkinnedMesh meshAsset = this.mesh.get();
        if (meshAsset == null) {
            return;
        }
        float partialAge = entity.tickCount + partialTicks;
        float xOffset = Mth.cos(partialAge * this.sway) * this.sway;
        float yOffset = partialAge * 0.01F;
        RenderType renderType = RenderType.energySwirl(this.texture, xOffset, yOffset);
        meshAsset.draw(poseStack, buffer, renderType, packedLight, 0.5F, 0.5F, 0.5F, 1.0F,
                OverlayTexture.NO_OVERLAY, entitypatch.getArmature(), poses);
    }
}
