package org.brahypno.maledict.client.entity.insatiate;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.insatiate.Insatiate;

public final class InsatiateRenderer extends MobRenderer<Insatiate, InsatiateModel> {
    private static final ResourceLocation HIDE =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/insatiate.png");

    public InsatiateRenderer(EntityRendererProvider.Context context) {
        super(context, new InsatiateModel(), 0.93F);
    }

    @Override public ResourceLocation getTextureLocation(Insatiate mob) { return HIDE; }
}
