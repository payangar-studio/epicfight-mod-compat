package com.payangar.epicfightcompat.compat.guardvillagers.patch;

import net.minecraft.world.item.ProjectileWeaponItem;
import tallestegg.guardvillagers.common.entities.Guard;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;
import yesman.epicfight.world.entity.ai.goal.AnimatedAttackGoal;
import yesman.epicfight.world.entity.ai.goal.CombatBehaviors;
import yesman.epicfight.world.entity.ai.goal.TargetChasingGoal;

public class GuardPatch extends HumanoidMobPatch<Guard> {
    public GuardPatch(Guard original) {
        super(original, Factions.VILLAGER);
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        this.commonAggresiveMobAnimatorInit(animator);
    }

    @Override
    public void updateMotion(boolean considerInaction) {
        super.commonAggressiveRangedMobUpdateMotion(considerInaction);
    }

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {
        // Guards keep their own GuardBowAttack / GuardMeleeGoal which extend
        // RangedBowAttackGoal / MeleeAttackGoal -- MobPatch#selectGoalToRemove
        // strips both, so EF replaces only the melee path. Leave the ranged
        // branch untouched: the original goal stays installed and drives the
        // bow / crossbow shots, while EF's AnimatedAttackGoal owns the melee.
        // The chase goal runs at the speed of Guard Villagers' own GuardMeleeGoal
        // (0.8), not the 1.0 that HumanoidMobPatch uses for every mob.
        if (holdingRangedWeapon) {
            return;
        }

        CombatBehaviors.Builder<HumanoidMobPatch<?>> builder = this.getHoldingItemWeaponMotionBuilder();

        if (builder != null) {
            this.original.goalSelector.addGoal(0, new AnimatedAttackGoal<>(this, builder.build(this)));
            this.original.goalSelector.addGoal(1, new TargetChasingGoal(this, this.getOriginal(), 0.8D, true));
        }
    }

    @Override
    public boolean isArmed() {
        return super.isArmed()
                || this.original.getMainHandItem().getItem() instanceof ProjectileWeaponItem;
    }
}
