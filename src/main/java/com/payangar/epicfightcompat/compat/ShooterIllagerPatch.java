package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.item.TieredItem;
import net.minecraft.world.item.UseAnim;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.network.common.AnimatorControlPacket;
import yesman.epicfight.network.server.SPAnimatorControl;
import yesman.epicfight.world.capabilities.EpicFightCapabilities;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.mob.AbstractIllagerPatch;
import yesman.epicfight.world.entity.ai.goal.AnimatedAttackGoal;
import yesman.epicfight.world.entity.ai.goal.TargetChasingGoal;

import java.util.Set;

/**
 * For illagers that only fight at range. Epic Fight gives humanoids a melee attack
 * that comes before the goals of the mob, so they would run up and never shoot. This
 * adds none, as Epic Fight does for the Pillager, whose patch only takes a Pillager.
 */
public class ShooterIllagerPatch<T extends PathfinderMob> extends AbstractIllagerPatch<T> {
    private static final int REARM_TICKS = 20;

    private int unarmedTicks;

    public ShooterIllagerPatch() {
        super(Factions.ILLAGER);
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

    /** Only what this patch adds: the default also removes some ranged attacks, such as the Marauder's. */
    @Override
    protected void selectGoalToRemove(Set<Goal> toRemove) {
        this.original.goalSelector.getAvailableGoals().stream()
                .map(WrappedGoal::getGoal)
                .filter(goal -> goal instanceof AnimatedAttackGoal || goal instanceof TargetChasingGoal)
                .forEach(toRemove::add);
    }

    /** They can pick up a sword or an axe, which their own goals cannot use. */
    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {
        if (this.original.getMainHandItem().getItem() instanceof TieredItem) {
            super.setAIAsInfantry(holdingRangedWeapon);
        }
    }

    @Override
    public void setAIAsMounted(Entity ridingEntity) {}

    /**
     * Epic Fight plays the shot from the ranged goals of the base game only, and some of
     * these mobs have their own. A potion is no weapon, so it has no shot to play.
     */
    private void onShoot(Projectile projectile) {
        // Epic Fight holds the shot for as long as the item is in use, and the Marauder never lets go.
        this.original.stopUsingItem();
        if (projectile instanceof ThrownPotion) {
            // Only for the clients: a dedicated server crashes on aiming animations.
            this.sendToAllPlayersTrackingMe(new SPAnimatorControl(AnimatorControlPacket.Action.PLAY,
                    Animations.BIPED_JAVELIN_THROW, this.original.getId(), 0.0F, false));
        } else {
            this.playShootingAnimation();
        }
    }

    @Override
    public void tick(LivingEvent.LivingTickEvent event) {
        super.tick(event);
        if (!this.isLogicalClient()) {
            this.rearm();
        }
    }

    private void rearm() {
        // The Marauder only aims when its attack starts, not after a throw or a stagger.
        boolean unarmed = this.original.isAggressive() && !this.original.isUsingItem() && !this.getEntityState().inaction()
                && this.original.getMainHandItem().getUseAnimation() == UseAnim.SPEAR;
        this.unarmedTicks = unarmed ? this.unarmedTicks + 1 : 0;
        if (this.unarmedTicks >= REARM_TICKS) {
            this.original.startUsingItem(InteractionHand.MAIN_HAND);
        }
    }

    @Mod.EventBusSubscriber(modid = EpicFightCompat.MOD_ID)
    public static final class Shots {
        private Shots() {}

        @SubscribeEvent
        public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
            if (event.getLevel().isClientSide() || event.loadedFromDisk()
                    || !(event.getEntity() instanceof Projectile projectile) || projectile.getOwner() == null) {
                return;
            }
            ShooterIllagerPatch<?> shooter = EpicFightCapabilities.getEntityPatch(projectile.getOwner(), ShooterIllagerPatch.class);
            if (shooter != null) {
                shooter.onShoot(projectile);
            }
        }
    }
}
