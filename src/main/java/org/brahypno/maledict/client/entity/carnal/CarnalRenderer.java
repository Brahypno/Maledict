package org.brahypno.maledict.client.entity.carnal;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.carnal.Carnal;

public final class CarnalRenderer extends MobRenderer<Carnal, CarnalModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/carnal.png");

    public CarnalRenderer(EntityRendererProvider.Context context) {
        super(context, new CarnalModel(), 0.54F);
    }

    @Override public ResourceLocation getTextureLocation(Carnal mob) { return SKIN; }
}
