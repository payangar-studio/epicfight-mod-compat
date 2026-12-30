package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.izofar.bygonenether.client.model.PiglinSkeletonModel;
import com.izofar.bygonenether.entity.PiglinSkeleton;
import com.payangar.epicfightcompat.compat.client.BakedMeshAccessor;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.CustomHeadLayer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.api.asset.AssetAccessor;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.client.model.transformer.HumanoidModelBaker;
import yesman.epicfight.client.renderer.patched.entity.PatchedLivingEntityRenderer;
import yesman.epicfight.client.renderer.patched.layer.PatchedHeadLayer;
import yesman.epicfight.client.renderer.patched.layer.PatchedItemInHandLayer;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;

/**
 * Patched renderer for the Piglin Skeleton. Its {@link PiglinSkeletonModel} is a
 * HumanoidModel with thin limbs and a snouted head, baked into an EF SkinnedMesh
 * via {@link HumanoidModelBaker#VANILLA_TRANSFORMER}.
 */
public class PPiglinSkeletonRenderer extends PatchedLivingEntityRenderer<PiglinSkeleton, SkeletonPatch<PiglinSkeleton>,
        PiglinSkeletonModel, HumanoidMobRenderer<PiglinSkeleton, PiglinSkeletonModel>, SkinnedMesh> {

    private final AssetAccessor<SkinnedMesh> mesh;

    public PPiglinSkeletonRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);

        PiglinSkeletonModel model = new PiglinSkeletonModel(PiglinSkeletonModel.createBodyLayer().bakeRoot());
        SkinnedMesh baked = HumanoidModelBaker.VANILLA_TRANSFORMER.transformArmorModel(model);
        this.mesh = new BakedMeshAccessor(
                ResourceLocation.fromNamespaceAndPath("epicfightcompat", "entity/piglin_skeleton"),
                baked);

        this.addPatchedLayer(ItemInHandLayer.class, new PatchedItemInHandLayer<>());
        this.addPatchedLayer(CustomHeadLayer.class, new PatchedHeadLayer<>());
    }

    @Override
    protected float getDefaultLayerHeightCorrection() {
        return 0.75F;
    }

    @Override
    public AssetAccessor<SkinnedMesh> getDefaultMesh() {
        return this.mesh;
    }
}
