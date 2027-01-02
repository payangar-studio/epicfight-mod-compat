package com.payangar.epicfightcompat.compat.eternalnether;

import fuzs.eternalnether.world.entity.monster.piglin.PiglinPrisoner;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.behavior.MoveToTargetSink;
import net.minecraft.world.entity.schedule.Activity;
import yesman.epicfight.api.animation.AnimationManager;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;
import yesman.epicfight.world.entity.ai.behavior.AnimatedCombatBehavior;
import yesman.epicfight.world.entity.ai.behavior.MoveToTargetSinkStopInaction;
import yesman.epicfight.world.entity.ai.brain.BrainRecomposer;
import yesman.epicfight.world.entity.ai.goal.CombatBehaviors;

/** Epic Fight's PiglinPatch, which only takes a Piglin, for the Prisoner that extends AbstractPiglin. */
public class PiglinPrisonerPatch extends HumanoidMobPatch<PiglinPrisoner> {
    /** One rank further than in the piglin brain, where Epic Fight looks for it. */
    private static final int MOVE_TO_TARGET_PRIORITY = 2;

    private boolean chaseReplaced;

    public PiglinPrisonerPatch(PiglinPrisoner original) {
        super(original, Factions.PIGLINS);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        animator.addLivingAnimation(LivingMotions.IDLE, Animations.PIGLIN_IDLE);
        animator.addLivingAnimation(LivingMotions.FALL, Animations.BIPED_FALL);
        animator.addLivingAnimation(LivingMotions.MOUNT, Animations.BIPED_MOUNT);
        animator.addLivingAnimation(LivingMotions.CELEBRATE,
                AnimationManager.byId(Animations.PIGLIN_CELEBRATE1.id() + this.original.getRandom().nextInt(3)));
        animator.addLivingAnimation(LivingMotions.ADMIRE, Animations.PIGLIN_ADMIRE);
        animator.addLivingAnimation(LivingMotions.WALK, Animations.PIGLIN_WALK);
        animator.addLivingAnimation(LivingMotions.CHASE, Animations.PIGLIN_WALK);
        animator.addLivingAnimation(LivingMotions.DEATH, Animations.PIGLIN_DEATH);
        animator.addLivingAnimation(LivingMotions.RELOAD, Animations.BIPED_CROSSBOW_RELOAD);
        animator.addLivingAnimation(LivingMotions.AIM, Animations.BIPED_CROSSBOW_AIM);
        animator.addLivingAnimation(LivingMotions.SHOT, Animations.BIPED_CROSSBOW_SHOT);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        if (this.original.getOffhandItem().is(ItemTags.PIGLIN_LOVED)) {
            this.currentLivingMotion = LivingMotions.ADMIRE;
        } else if (this.original.isDancing()) {
            this.currentLivingMotion = LivingMotions.CELEBRATE;
        } else {
            this.commonAggressiveRangedMobUpdateMotion(considerInaction);
        }
    }

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {
        CombatBehaviors.Builder<HumanoidMobPatch<?>> builder = this.getHoldingItemWeaponMotionBuilder();
        BrainRecomposer.recomposePiglinBrain(this.original.getBrain(),
                builder == null ? null : new AnimatedCombatBehavior<>(this, builder.build(this)),
                new MoveToTargetSinkStopInaction());
        // Once only: this runs again on every hand change, and a running MoveToTargetSink that is
        // swapped out never clears its path, which leaves the next one unable to start.
        if (!this.chaseReplaced) {
            BrainRecomposer.replaceBehavior(this.original.getBrain(), Activity.CORE, MOVE_TO_TARGET_PRIORITY,
                    new MoveToTargetSinkStopInaction(), MoveToTargetSink.class);
            this.chaseReplaced = true;
        }
    }

    @Override
    public void setAIAsMounted(Entity ridingEntity) {}
}
