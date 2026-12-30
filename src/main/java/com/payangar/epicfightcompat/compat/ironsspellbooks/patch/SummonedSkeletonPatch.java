package com.payangar.epicfightcompat.compat.ironsspellbooks.patch;

import com.payangar.epicfightcompat.compat.SummonHits;
import io.redspace.ironsspellbooks.entity.mobs.SummonedSkeleton;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

public class SummonedSkeletonPatch extends SkeletonPatch<SummonedSkeleton> {
    public SummonedSkeletonPatch(SummonedSkeleton original) {
        super(original);
    }

    /**
     * While rising from the ground the mob is drawn by GeckoLib, whose renderer the
     * patched renderer cannot use.
     */
    @Override
    public boolean overrideRender() {
        return !this.original.isAnimatingRise() && super.overrideRender();
    }

    @Override
    public AttackResult attack(EpicFightDamageSource damageSource, Entity target, InteractionHand hand) {
        return SummonHits.credit(this, damageSource, target, () -> super.attack(damageSource, target, hand));
    }
}
