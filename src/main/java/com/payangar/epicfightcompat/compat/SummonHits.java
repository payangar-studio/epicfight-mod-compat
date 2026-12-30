package com.payangar.epicfightcompat.compat;

import com.payangar.epicfightcompat.EpicFightCompat;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import yesman.epicfight.api.utils.AttackResult;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

import java.util.function.Supplier;

/**
 * Epic Fight credits a hit to the entity that caused the damage. Mods that name the
 * summoner there leave the summon's own hits counted as missed: no hit sound, no
 * particles, and a swing that never reaches its limit of targets, so it goes on to
 * hurt everything in reach. This reads the hit from the health the target lost, or
 * from its shield.
 */
@EventBusSubscriber(modid = EpicFightCompat.MOD_ID)
public final class SummonHits {
    /** Whose shield last stopped a hit. Hits only happen on the server thread. */
    private static LivingEntity lastBlocker;

    private SummonHits() {}

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onShieldBlock(LivingShieldBlockEvent event) {
        if (event.getBlocked()) {
            lastBlocker = event.getEntity();
        }
    }

    public static AttackResult credit(LivingEntityPatch<?> summon, Entity target, Supplier<AttackResult> attack) {
        LivingEntity victim = victim(target);
        if (victim == null) {
            return attack.get();
        }
        float before = health(victim);
        lastBlocker = null;
        AttackResult result = attack.get();
        boolean shielded = lastBlocker == victim;
        lastBlocker = null;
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
