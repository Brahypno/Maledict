package org.brahypno.maledict.client.entity.congregate;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.congregate.Congregate;

public final class CongregateRenderer extends MobRenderer<Congregate, CongregateModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/congregate.png");

    public CongregateRenderer(EntityRendererProvider.Context context) {
        super(context, new CongregateModel(), 0.46F);
    }

    @Override public ResourceLocation getTextureLocation(Congregate mob) { return SKIN; }
}
