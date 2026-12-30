package com.payangar.epicfightcompat.compat.ironsspellbooks.patch;

import io.redspace.ironsspellbooks.entity.mobs.SummonedZombie;
import yesman.epicfight.world.capabilities.entitypatch.mob.ZombiePatch;

public class SummonedZombiePatch extends ZombiePatch<SummonedZombie> {
    public SummonedZombiePatch(SummonedZombie original) {
        super(original);
    }

    /**
     * While rising from the ground the mob is drawn by GeckoLib, whose renderer the
     * patched renderer cannot use.
     */
    @Override
    public boolean overrideRender() {
        return !this.original.isAnimatingRise() && super.overrideRender();
    }
}
