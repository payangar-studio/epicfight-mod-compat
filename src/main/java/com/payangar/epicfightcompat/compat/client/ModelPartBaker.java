package com.payangar.epicfightcompat.compat.client;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;
import yesman.epicfight.api.client.model.MeshPartDefinition;
import yesman.epicfight.api.client.model.SingleGroupVertexBuilder;
import yesman.epicfight.api.client.model.transformer.VanillaModelTransformer.VanillaMeshPartDefinition;
import yesman.epicfight.api.utils.math.QuaternionUtils;
import yesman.epicfight.api.utils.math.Vec2f;
import yesman.epicfight.api.utils.math.Vec3f;

import java.util.List;
import java.util.Map;

/**
 * Turns vanilla {@link ModelPart} cubes into Epic Fight mesh vertices bound to a
 * single joint, for the models that {@code HumanoidModelBaker} cannot read because
 * they are not a {@code HumanoidModel}.
 */
public final class ModelPartBaker {
    private ModelPartBaker() {}

    /** Pose that brings vanilla model coordinates to EF entity space (y up, origin at the feet). */
    public static PoseStack modelSpace() {
        PoseStack poseStack = new PoseStack();
        poseStack.mulPose(QuaternionUtils.YP.rotationDegrees(180.0F));
        poseStack.mulPose(QuaternionUtils.XP.rotationDegrees(180.0F));
        poseStack.translate(0.0F, -24.0F, 0.0F);
        return poseStack;
    }

    public static void bakeRigidPart(PoseStack poseStack, String name, ModelPart part, int jointId,
                                       List<SingleGroupVertexBuilder> vertices,
                                       Map<MeshPartDefinition, IntList> indices,
                                       IndexCounter counter) {
        PartPose initialPose = part.getInitialPose();
        poseStack.pushPose();
        poseStack.translate(initialPose.x, initialPose.y, initialPose.z);
        poseStack.mulPose(new Quaternionf().rotationZYX(initialPose.zRot, initialPose.yRot, initialPose.xRot));

        MeshPartDefinition partDef = VanillaMeshPartDefinition.of(name);
        for (ModelPart.Cube cube : part.cubes) {
            bakeQuad(poseStack, partDef, cube, jointId, vertices, indices, counter);
        }
        for (Map.Entry<String, ModelPart> child : part.children.entrySet()) {
            bakeRigidPart(poseStack, child.getKey(), child.getValue(), jointId, vertices, indices, counter);
        }

        poseStack.popPose();
    }

    private static void bakeQuad(PoseStack poseStack, MeshPartDefinition partDef, ModelPart.Cube cube,
                                  int jointId, List<SingleGroupVertexBuilder> vertices,
                                  Map<MeshPartDefinition, IntList> indices,
                                  IndexCounter counter) {
        for (ModelPart.Polygon quad : cube.polygons) {
            Vector3f norm = new Vector3f(quad.normal);
            norm.mul(poseStack.last().normal());
            Matrix4f matrix = poseStack.last().pose();

            for (ModelPart.Vertex vertex : quad.vertices) {
                Vector4f pos = new Vector4f(vertex.pos, 1.0F);
                pos.mul(matrix);
                emitVertex(vertices, pos.x(), pos.y(), pos.z(), norm, vertex.u, vertex.v, jointId);
            }

            counter.triangulate(indices, partDef);
        }
    }

    public static void emitVertex(List<SingleGroupVertexBuilder> vertices,
                                    float x, float y, float z, Vector3f norm, float u, float v, int jointId) {
        vertices.add(new SingleGroupVertexBuilder()
                .setPosition(new Vec3f(x, y, z).scale(0.0625F))
                .setNormal(new Vec3f(norm.x(), norm.y(), norm.z()))
                .setTextureCoordinate(new Vec2f(u, v))
                .setEffectiveJointIDs(new Vec3f(jointId, 0, 0))
                .setEffectiveJointWeights(new Vec3f(1.0F, 0.0F, 0.0F))
                .setEffectiveJointNumber(1));
    }

    /**
     * Epic Fight keeps {@code PartTransformer.triangluatePolygon} and its
     * {@code IndexCounter} package-private on 1.20.1, so the quad-to-triangle
     * index layout is reproduced here: corners are emitted as (0, 1, 3, 3, 1, 2),
     * each repeated three times because the mesh stores one index per vertex
     * attribute, then the base advances by one quad.
     */
    public static final class IndexCounter {
        private static final int[] CORNERS = {0, 1, 3, 3, 1, 2};

        private int base;

        public void triangulate(Map<MeshPartDefinition, IntList> indices, MeshPartDefinition partDefinition) {
            IntList list = indices.computeIfAbsent(partDefinition, key -> new IntArrayList());

            for (int corner : CORNERS) {
                for (int i = 0; i < 3; i++) {
                    list.add(this.base + corner);
                }
            }

            this.base += 4;
        }
    }
}
