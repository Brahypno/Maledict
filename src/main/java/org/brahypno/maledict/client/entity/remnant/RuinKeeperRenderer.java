package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.RuinKeeper;

public final class RuinKeeperRenderer extends MobRenderer<RuinKeeper, RuinKeeperModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/ruin_keeper.png");

    public RuinKeeperRenderer(EntityRendererProvider.Context context) {
        super(context, new RuinKeeperModel(), 0.78F);
    }

    @Override public ResourceLocation getTextureLocation(RuinKeeper mob) { return SKIN; }
}
