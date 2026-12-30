package com.payangar.epicfightcompat.compat.bygonenether;

import com.izofar.bygonenether.entity.Corpor;
import com.izofar.bygonenether.entity.WarpedEnderMan;
import com.izofar.bygonenether.entity.Wex;
import com.izofar.bygonenether.entity.WitherSkeletonKnight;
import com.izofar.bygonenether.entity.Wraither;
import com.izofar.bygonenether.entity.PiglinHunter;
import com.izofar.bygonenether.entity.PiglinPrisoner;
import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightPatchHelper;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import com.payangar.epicfightcompat.compat.bygonenether.client.PCorporRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPiglinHunterRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPiglinPrisonerRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPiglinSkeletonRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PPixlinRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWarpedEnderManRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWexRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWitherSkeletonKnightRenderer;
import com.payangar.epicfightcompat.compat.bygonenether.client.PWraitherRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.monster.Skeleton;
import net.minecraft.world.entity.monster.Vex;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.client.forgeevent.PatchedRenderersEvent;
import yesman.epicfight.api.forgeevent.EntityPatchRegistryEvent;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.mob.EndermanPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.PiglinPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.WitherSkeletonPatch;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

import java.util.Optional;

/**
 * Bygone Nether compat module. Drives everything from Java -- no datapack JSON --
 * because declaring a {@code "preset": ...} datapack would trigger
 * {@code RenderEngine.registerCustomEntityRenderer(...)} and overwrite our
 * patched renderers with EF's stock vanilla-preset renderer, dropping the mod's
 * custom textures, models and overlay layers (the visual problems the user
 * reported: misplaced enderman eyes, lost wraither glow, generic wither
 * skeleton textures, lost hoglin-skull trophy on the Piglin Hunter).
 *
 * <p>Mapping:
 * <ul>
 *   <li>{@code wex} -> {@link VexPatch} + BIPED armature, custom {@code WexModel} bake.</li>
 *   <li>{@code warped_enderman} -> {@link EndermanPatch} + BIPED armature, custom
 *       {@code WarpedEndermanModel} bake (vines included), patched eyes layer.</li>
 *   <li>{@code piglin_hunter} -> {@link PiglinPatch} + BIPED armature, hoglin-skull
 *       trophy preserved via a {@code bodyParts()} override.</li>
 *   <li>{@code wraither}, {@code wither_skeleton_knight}, {@code corpor} ->
 *       {@link WitherSkeletonPatch} + SKELETON armature. Wraither rides vanilla
 *       {@code SkeletonModel} + stock {@code Meshes.SKELETON}; the other two
 *       have custom HumanoidModels that are baked.</li>
 *   <li>{@code piglin_skeleton} -> {@link SkeletonPatch} + SKELETON armature,
 *       custom HumanoidModel bake.</li>
 *   <li>{@code pixlin} -> {@link VexPatch} with the stock vex armature and mesh,
 *       plus a layer for its snout and tusks.</li>
 * </ul>
 *
 * <p>{@code piglin_prisoner} extends {@code AbstractPiglin}, so neither
 * {@code PiglinPatch} ({@code Piglin}) nor {@code PiglinBrutePatch}
 * ({@code PiglinBrute}) accept it without a {@code ClassCastException}. We
 * fall back on {@link ZombiePatch} (generic on {@code PathfinderMob}, biped
 * animations) so the Prisoner gets EF combat motion -- the original had no
 * animation at all under the datapack route.
 *
 * <p>Skipped entities (no clean mapping):
 * <ul>
 *   <li>{@code wither_skeleton_horse} -- no EF horse patch.</li>
 *   <li>{@code warped_ender_pearl} -- projectile, no relevant preset.</li>
 * </ul>
 */
public final class BygoneNetherModule implements CompatModule {
    private static final String MOD_ID = "bygonenether";

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    @Override
    public void registerAttributes(EntityAttributeModificationEvent event) {
        EpicFightAttributeHelper.common(wex(), event);
        EpicFightAttributeHelper.common(warpedEnderman(), event);
        EpicFightAttributeHelper.humanoid(piglinHunter(), event);
        EpicFightAttributeHelper.humanoid(piglinPrisoner(), event);
        EpicFightAttributeHelper.humanoid(wraither(), event);
        EpicFightAttributeHelper.humanoid(knight(), event);
        EpicFightAttributeHelper.humanoid(corpor(), event);
        piglinSkeleton().ifPresent(entityType -> EpicFightAttributeHelper.humanoid(entityType, event));
        pixlin().ifPresent(entityType -> EpicFightAttributeHelper.common(entityType, event));
    }

    @Override
    public void registerEntityPatches(EntityPatchRegistryEvent event) {
        // Generic patches on PathfinderMob -- clean type-safe registration.
        EpicFightPatchHelper.registerEntityPatch(event, wraither(), WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, knight(), WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, corpor(), WitherSkeletonPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, piglinPrisoner(), ZombiePatch::new);
        piglinSkeleton().ifPresent(entityType -> EpicFightPatchHelper.registerEntityPatch(event, entityType, SkeletonPatch::new));

        // VexPatch, EndermanPatch and PiglinPatch are bound to their fixed
        // vanilla type (Vex, EnderMan, Piglin). Bygone Nether's Wex, Pixlin,
        // WarpedEnderMan and PiglinHunter extend exactly those, so the cast EF
        // performs when it attaches the patch succeeds at runtime.
        EpicFightPatchHelper.registerEntityPatch(event, wex(), VexPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, warpedEnderman(), EndermanPatch::new);
        EpicFightPatchHelper.registerEntityPatch(event, piglinHunter(), PiglinPatch::new);
        pixlin().ifPresent(entityType -> EpicFightPatchHelper.registerEntityPatch(event, entityType, VexPatch::new));
    }

    @Override
    public void registerArmatures() {
        Armatures.registerEntityTypeArmature(wex(), Armatures.BIPED);
        // ENDERMAN armature pairs with the stock Meshes.ENDERMAN we ride in
        // PWarpedEnderManRenderer; BIPED-baked custom mesh would mismatch its
        // joint indices (BIPED Head=9 vs ENDERMAN Head=15, etc.).
        Armatures.registerEntityTypeArmature(warpedEnderman(), Armatures.ENDERMAN);
        // PIGLIN armature pairs with stock Meshes.PIGLIN used by both piglin
        // renderers (Hunter has a custom HumanoidModel bake that still aligns
        // with BIPED IDs -- but since PIGLIN extends HumanoidArmature with the
        // same joint name->index layout for the core biped joints, both work).
        Armatures.registerEntityTypeArmature(piglinHunter(), Armatures.BIPED);
        Armatures.registerEntityTypeArmature(piglinPrisoner(), Armatures.PIGLIN);
        Armatures.registerEntityTypeArmature(wraither(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(knight(), Armatures.SKELETON);
        Armatures.registerEntityTypeArmature(corpor(), Armatures.SKELETON);
        piglinSkeleton().ifPresent(entityType -> Armatures.registerEntityTypeArmature(entityType, Armatures.SKELETON));
        pixlin().ifPresent(entityType -> Armatures.registerEntityTypeArmature(entityType, Armatures.VEX));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerPatchedRenderers(PatchedRenderersEvent.Add event) {
        event.addPatchedEntityRenderer(wex(), entityType -> new PWexRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(warpedEnderman(), entityType -> new PWarpedEnderManRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinHunter(), entityType -> new PPiglinHunterRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(piglinPrisoner(), entityType -> new PPiglinPrisonerRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(wraither(), entityType -> new PWraitherRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(knight(), entityType -> new PWitherSkeletonKnightRenderer(event.getContext(), entityType));
        event.addPatchedEntityRenderer(corpor(), entityType -> new PCorporRenderer(event.getContext(), entityType));
        piglinSkeleton().ifPresent(skeleton -> event.addPatchedEntityRenderer(skeleton,
                entityType -> new PPiglinSkeletonRenderer(event.getContext(), entityType)));
        pixlin().ifPresent(pixlin -> event.addPatchedEntityRenderer(pixlin,
                entityType -> new PPixlinRenderer(event.getContext(), entityType)));
    }

    // Looked up by id: the fields of the mod's ModEntityTypes changed type in 1.4,
    // so referencing them ties the jar to one side of that version.

    private static EntityType<Wex> wex() {
        return type("wex");
    }

    private static EntityType<WarpedEnderMan> warpedEnderman() {
        return type("warped_enderman");
    }

    private static EntityType<PiglinHunter> piglinHunter() {
        return type("piglin_hunter");
    }

    private static EntityType<PiglinPrisoner> piglinPrisoner() {
        return type("piglin_prisoner");
    }

    private static EntityType<Wraither> wraither() {
        return type("wraither");
    }

    private static EntityType<WitherSkeletonKnight> knight() {
        return type("wither_skeleton_knight");
    }

    private static EntityType<Corpor> corpor() {
        return type("corpor");
    }

    /** Only exists since Bygone Nether 1.4. */
    private static Optional<EntityType<Skeleton>> piglinSkeleton() {
        return optionalType("piglin_skeleton");
    }

    /** Only exists since Bygone Nether 1.4. */
    private static Optional<EntityType<Vex>> pixlin() {
        return optionalType("pixlin");
    }

    private static <E extends Entity> EntityType<E> type(String path) {
        return BygoneNetherModule.<E>optionalType(path).orElseThrow();
    }

    @SuppressWarnings("unchecked")
    private static <E extends Entity> Optional<EntityType<E>> optionalType(String path) {
        return BuiltInRegistries.ENTITY_TYPE.getOptional(ResourceLocation.fromNamespaceAndPath(MOD_ID, path))
                .map(entityType -> (EntityType<E>) entityType);
    }
}
