package com.payangar.epicfightcompat.compat.ironsspellbooks.patch;

import com.payangar.epicfightcompat.compat.SummonHits;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.Vec3;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.mob.VexPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

import java.util.EnumSet;

public class SummonedVexPatch extends VexPatch {
    /** Beyond this, the charge of {@link VexPatch} does not start. */
    private static final double CHARGE_RANGE_SQR = 49.0;

    @Override
    protected void initAI() {
        super.initAI();
        this.original.goalSelector.addGoal(4, new ApproachTargetGoal());
    }

    @Override
    public AttackResult attack(EpicFightDamageSource damageSource, Entity target, InteractionHand hand) {
        return SummonHits.credit(this, damageSource, target, () -> super.attack(damageSource, target, hand));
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
                Vec3 eyes = target.getEyePosition();
                SummonedVexPatch.this.original.getMoveControl().setWantedPosition(eyes.x, eyes.y, eyes.z, 1.0);
            }
        }
    }
}
