package com.payangar.epicfightcompat.compat.illagerinvasion.client;

import com.google.common.collect.ImmutableList;
import net.minecraft.client.model.geom.ModelPart;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Reshapes an illager-style {@link ModelPart} root so it satisfies the
 * {@code HumanoidModel(ModelPart)} constructor contract.
 *
 * <p>Vanilla {@code HumanoidModel} expects {@code hat} as a <b>direct child of
 * root</b> ({@code root.getChild("hat")}). Illager-shaped models from Mojang
 * ({@code IllagerModel}) and from Illager Invasion ({@code HatIllagerEntityModel},
 * {@code BrimmedHatIllagerEntityModel}, {@code IllagerWithStaffEntityModel},
 * {@code ArmoredIllagerEntityModel}, {@code InvokerEntityModel}) instead put
 * {@code hat} as a child of {@code head} -- because they extend
 * {@code HierarchicalModel}, not {@code HumanoidModel}.
 *
 * <p>This wrapper adds an empty {@code hat} at root level so
 * {@code new HumanoidModel<>(wrappedRoot)} doesn't blow up looking for it. The real
 * one stays under {@code head}, which EF bakes with its children: exposing it at root
 * level too would bake it twice, and a glowing layer would then be twice as bright there.
 */
final class IllagerRootWrapper {
    private IllagerRootWrapper() {}

    /**
     * @param originalRoot the {@code root} from {@code context.bakeLayer(...)}; expected to have
     *                     children named {@code head}, {@code body}, {@code right_arm},
     *                     {@code left_arm}, {@code right_leg}, {@code left_leg}, with {@code hat}
     *                     hosted as a child of {@code head}.
     * @return a freshly minted {@link ModelPart} root with the seven standard biped children
     *         (with an empty {@code hat}). The standalone {@code arms}
     *         part used only for the illager CROSSED pose is dropped -- EF never enters that pose.
     */
    static ModelPart withRootHat(ModelPart originalRoot) {
        Map<String, ModelPart> children = new LinkedHashMap<>();
        children.put("head", originalRoot.getChild("head"));
        children.put("hat", new ModelPart(ImmutableList.of(), Map.of()));
        children.put("body", originalRoot.getChild("body"));
        children.put("right_arm", originalRoot.getChild("right_arm"));
        children.put("left_arm", originalRoot.getChild("left_arm"));
        children.put("right_leg", originalRoot.getChild("right_leg"));
        children.put("left_leg", originalRoot.getChild("left_leg"));

        return new ModelPart(ImmutableList.of(), children);
    }
}
