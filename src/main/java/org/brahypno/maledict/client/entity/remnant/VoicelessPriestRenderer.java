package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.VoicelessPriest;

public final class VoicelessPriestRenderer extends MobRenderer<VoicelessPriest, VoicelessPriestModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/voiceless_priest.png");

    public VoicelessPriestRenderer(EntityRendererProvider.Context context) {
        super(context, new VoicelessPriestModel(), 0.48F);
    }

    @Override public ResourceLocation getTextureLocation(VoicelessPriest mob) { return SKIN; }
}
