package com.payangar.epicfightcompat.compat.ironsspellbooks.patch;

import com.payangar.epicfightcompat.compat.SummonHits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Vex;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

public class SummonedVexPatch extends VexPatch {
    public SummonedVexPatch(Vex original) {
        super(original);
    }

    @Override
    public AttackResult attack(EpicFightDamageSource damageSource, Entity target, InteractionHand hand) {
        return SummonHits.credit(this, target, () -> super.attack(damageSource, target, hand));
    }
}
