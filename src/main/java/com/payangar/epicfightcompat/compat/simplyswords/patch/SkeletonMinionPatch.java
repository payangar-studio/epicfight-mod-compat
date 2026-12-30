package com.payangar.epicfightcompat.compat.simplyswords.patch;

import com.payangar.epicfightcompat.compat.SummonHits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Skeleton;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.mob.SkeletonPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

public class SkeletonMinionPatch extends SkeletonPatch<Skeleton> {
    public SkeletonMinionPatch(Skeleton original) {
        super(original);
    }

    @Override
    public AttackResult attack(EpicFightDamageSource damageSource, Entity target, InteractionHand hand) {
        return SummonHits.credit(this, damageSource, target, () -> super.attack(damageSource, target, hand));
    }
}
