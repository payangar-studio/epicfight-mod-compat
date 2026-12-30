package com.payangar.epicfightcompat.compat.ironsspellbooks.patch;

import com.payangar.epicfightcompat.compat.SummonHits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.monster.Vex;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

import java.util.EnumSet;

public class SummonedVexPatch extends VexPatch {
    /** Beyond this, the charge of {@link VexPatch} does not start. */
    private static final double CHARGE_RANGE_SQR = 49.0;

    public SummonedVexPatch(Vex original) {
        super(original);
    }

    @Override
    protected void initAI() {
        super.initAI();
        this.original.goalSelector.addGoal(4, new ApproachTargetGoal());
    }

    /**
     * A vex passes through blocks, so it never lands, except during an EF charge, where
     * the height lost in every charge so far would hurt it at once.
     */
    @Override
    public void preTickServer() {
        super.preTickServer();
        this.original.resetFallDistance();
    }

    @Override
    public AttackResult attack(EpicFightDamageSource damageSource, Entity target, InteractionHand hand) {
        return SummonHits.credit(this, target, () -> super.attack(damageSource, target, hand));
    }

    /**
     * EF replaces the charge of the mod, which flew at the target from any distance,
     * with one that only starts nearby. This covers the way there.
     */
    private final class ApproachTargetGoal extends Goal {
        private ApproachTargetGoal() {
            this.setFlags(EnumSet.of(Flag.MOVE));
        }

        @Override
        public boolean canUse() {
            LivingEntity target = SummonedVexPatch.this.original.getTarget();
            return target != null && target.isAlive() && !SummonedVexPatch.this.getEntityState().inaction()
                    && SummonedVexPatch.this.original.distanceToSqr(target) >= CHARGE_RANGE_SQR;
        }

        @Override
        public void tick() {
            LivingEntity target = SummonedVexPatch.this.original.getTarget();
            if (target != null) {
                // The feet, from where the range is measured: the eyes of a giant are out of it.
                SummonedVexPatch.this.original.getMoveControl().setWantedPosition(target.getX(), target.getY(), target.getZ(), 1.0);
            }
        }
    }
}
