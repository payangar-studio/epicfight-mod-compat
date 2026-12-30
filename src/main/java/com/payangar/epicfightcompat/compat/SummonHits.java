package com.payangar.epicfightcompat.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.function.Supplier;

/**
 * Epic Fight credits a hit to the entity that caused the damage. Mods that name the
 * summoner there leave the summon's own hits counted as missed: no hit sound, no
 * particles, and a swing that never reaches its limit of targets, so it goes on to
 * hurt everything in reach. This reads the hit from the health the target lost.
 */
public final class SummonHits {
    private SummonHits() {}

    public static AttackResult credit(LivingEntityPatch<?> summon, Entity target, Supplier<AttackResult> attack) {
        float before = health(target);
        AttackResult result = attack.get();
        float lost = before - health(target);
        if (result.resultType.shouldCount() || lost <= 0.0F) {
            return result;
        }
        summon.setLastAttackSuccess(true);
        return AttackResult.success(lost);
    }

    private static float health(Entity entity) {
        return entity instanceof LivingEntity living ? living.getHealth() + living.getAbsorptionAmount() : 0.0F;
    }
}
