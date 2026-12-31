package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.mob.AbstractIllagerPatch;

import java.util.Set;

/**
 * For illagers that only fight at range. Epic Fight gives humanoids a melee attack
 * that comes before the goals of the mob, so they would run up and never shoot. This
 * adds none, as Epic Fight does for the Pillager, whose patch only takes a Pillager.
 */
public class ShooterIllagerPatch<T extends PathfinderMob> extends AbstractIllagerPatch<T> {
    public ShooterIllagerPatch(T original) {
        super(original, Factions.ILLAGER);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        this.commonAggresiveMobAnimatorInit(animator);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        this.commonAggressiveRangedMobUpdateMotion(considerInaction);
    }

    /** Nothing: the default also removes some ranged attacks, such as the Marauder's. */
    @Override
    protected void selectGoalToRemove(Set<Goal> toRemove) {}

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {}

    @Override
    public void setAIAsMounted(Entity ridingEntity) {}
}
