package com.payangar.epicfightcompat.compat.bygonenether.client;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.EntityType;
import yesman.epicfight.client.renderer.patched.entity.PVexRenderer;

/**
 * Patched renderer for the Pixlin. Its model has the proportions and the texture
 * layout of a vex, so the stock vex mesh fits; {@link PixlinSnoutLayer} adds the rest.
 */
public class PPixlinRenderer extends PVexRenderer {
    public PPixlinRenderer(EntityRendererProvider.Context context, EntityType<?> entityType) {
        super(context, entityType);
        this.addCustomLayer(new PixlinSnoutLayer());
    }
}
