package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.entity.PartEntity;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;
import yesman.epicfight.world.damagesource.EpicFightDamageSource;

import java.util.function.Supplier;

/**
 * Epic Fight credits a hit to the entity that caused the damage. Mods that name the
 * summoner there leave the summon's own hits counted as missed: no hit sound, no
 * particles, and a swing that never reaches its limit of targets, so it goes on to
 * hurt everything in reach. This reads the hit from the health the target lost, or
 * from its shield.
 */
public final class SummonHits {
    private SummonHits() {}

    public static AttackResult credit(LivingEntityPatch<?> summon, EpicFightDamageSource damageSource, Entity target,
                                      Supplier<AttackResult> attack) {
        LivingEntity victim = victim(target);
        if (victim == null) {
            return attack.get();
        }
        // Read before the hit, which can disable the shield.
        boolean shielded = victim.isDamageSourceBlocked(damageSource);
        float before = health(victim);
        AttackResult result = attack.get();
        float lost = before - health(victim);
        if (result.resultType.shouldCount() || (lost <= 0.0F && !shielded)) {
            return result;
        }
        summon.setLastAttackSuccess(true);
        return lost > 0.0F ? AttackResult.success(lost) : AttackResult.blocked(0.0F);
    }

    /** The mob itself when the target is one of its parts, as for the Ender Dragon. */
    private static LivingEntity victim(Entity target) {
        Entity whole = target instanceof PartEntity<?> part ? part.getParent() : target;
        return whole instanceof LivingEntity living ? living : null;
    }

    private static float health(LivingEntity entity) {
        return entity.getHealth() + entity.getAbsorptionAmount();
    }
}
