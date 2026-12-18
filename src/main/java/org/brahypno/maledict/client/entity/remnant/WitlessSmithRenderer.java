package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.WitlessSmith;

public final class WitlessSmithRenderer extends MobRenderer<WitlessSmith, WitlessSmithModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/witless_smith.png");

    public WitlessSmithRenderer(EntityRendererProvider.Context context) {
        super(context, new WitlessSmithModel(), 0.67F);
    }

    @Override public ResourceLocation getTextureLocation(WitlessSmith mob) { return SKIN; }
}
