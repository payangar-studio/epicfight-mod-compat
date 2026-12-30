package com.payangar.epicfightcompat.compat.simplyswords;

import com.payangar.epicfightcompat.compat.CompatModule;
import com.payangar.epicfightcompat.compat.EpicFightAttributeHelper;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;

public final class SimplySwordsModule implements CompatModule {
    private static final String MOD_ID = "simplyswords";
    private static final ResourceLocation SKELETON_MINION =
            ResourceLocation.fromNamespaceAndPath(MOD_ID, "skeleton_minion");

    @Override
    public String requiredModId() {
        return MOD_ID;
    }

    /** Looked up by id because the minion only exists since Simply Swords 1.70. */
    @Override
    @SuppressWarnings("unchecked")
    public void registerAttributes(EntityAttributeModificationEvent event) {
        BuiltInRegistries.ENTITY_TYPE.getOptional(SKELETON_MINION).ifPresent(
                entityType -> EpicFightAttributeHelper.humanoid((EntityType<? extends LivingEntity>) entityType, event));
    }
}
