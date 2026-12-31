package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownPotion;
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

import java.util.Set;

/**
 * For illagers that only fight at range. Epic Fight gives humanoids a melee attack
 * that comes before the goals of the mob, so they would run up and never shoot. This
 * adds none, as Epic Fight does for the Pillager, whose patch only takes a Pillager.
 */
public class ShooterIllagerPatch<T extends PathfinderMob> extends AbstractIllagerPatch<T> {
    private static final int REARM_TICKS = 20;

    private int rearmIn;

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

    /** Nothing: the default also removes some ranged attacks, such as the Marauder's. */
    @Override
    protected void selectGoalToRemove(Set<Goal> toRemove) {}

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {}

    @Override
    public void setAIAsMounted(Entity ridingEntity) {}

    /**
     * Epic Fight plays the shot from the ranged goals of the base game only, and some of
     * these mobs have their own. A potion is no weapon, so it has no shot to play.
     */
    private void onShoot(Projectile projectile) {
        // Epic Fight holds the shot for as long as the item is in use, and the Marauder never lets go.
        if (this.original.isUsingItem()) {
            this.original.stopUsingItem();
            this.rearmIn = REARM_TICKS;
        }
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
        if (this.rearmIn > 0 && --this.rearmIn == 0 && this.original.isAggressive() && !this.original.isUsingItem()) {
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
