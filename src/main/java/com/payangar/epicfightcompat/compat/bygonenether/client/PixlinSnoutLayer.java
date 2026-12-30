package com.payangar.epicfightcompat.compat.bygonenether.client;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.izofar.bygonenether.client.model.PixlinModel;
import com.mojang.blaze3d.vertex.PoseStack;
import com.payangar.epicfightcompat.compat.client.ModelPartBaker;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.model.VexModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.Vex;
import yesman.epicfight.api.client.model.MeshPartDefinition;
import yesman.epicfight.api.client.model.SingleGroupVertexBuilder;
import yesman.epicfight.api.client.model.SkinnedMesh;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;

import java.util.List;
import java.util.Map;

/**
 * Draws what sets the Pixlin's head apart from a vex's: the snout and tusks, which
 * are the children of the head in {@link PixlinModel}.
 */
public class PixlinSnoutLayer extends PatchedLayer<Vex, VexPatch, VexModel, RenderLayer<Vex, VexModel>> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("bygonenether", "textures/entity/piglin/pixlin.png");

    private final SkinnedMesh mesh = bake();

    private static SkinnedMesh bake() {
        ModelPart head = PixlinModel.createBodyLayer().bakeRoot().getChild("head");
        int headJoint = Armatures.VEX.get().head.getId();

        List<SingleGroupVertexBuilder> vertices = Lists.newArrayList();
        Map<MeshPartDefinition, IntList> indices = Maps.newHashMap();
        ModelPartBaker.IndexCounter counter = new ModelPartBaker.IndexCounter();

        PartPose headPose = head.getInitialPose();
        PoseStack poseStack = ModelPartBaker.modelSpace();
        poseStack.translate(headPose.x, headPose.y, headPose.z);
        head.children.forEach((name, part) ->
                ModelPartBaker.bakeRigidPart(poseStack, name, part, headJoint, vertices, indices, counter));

        return SingleGroupVertexBuilder.loadVertexInformation(vertices, indices);
    }

    @Override
    protected void renderLayer(VexPatch entitypatch, Vex entity, RenderLayer<Vex, VexModel> vanillaLayer,
                               PoseStack poseStack, MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                               float bob, float yRot, float xRot, float partialTicks) {
        if (entity.isInvisible()) {
            return;
        }
        this.mesh.draw(poseStack, buffer, RenderType.entityCutoutNoCull(TEXTURE), packedLight, 1.0F, 1.0F, 1.0F, 1.0F,
                LivingEntityRenderer.getOverlayCoords(entity, 0.0F), entitypatch.getArmature(), poses);
    }
}
