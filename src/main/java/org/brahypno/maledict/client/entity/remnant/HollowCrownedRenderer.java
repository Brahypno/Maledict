package org.brahypno.maledict.client.entity.remnant;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.HollowCrowned;

public final class HollowCrownedRenderer extends MobRenderer<HollowCrowned, HollowCrownedModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/hollow_crowned.png");

    public HollowCrownedRenderer(EntityRendererProvider.Context context) {
        super(context, new HollowCrownedModel(), 1.125F);
    }

    @Override protected void scale(HollowCrowned mob, PoseStack pose, float partialTick) {
        pose.scale(1.25F, 1.25F, 1.25F);
    }

    @Override public ResourceLocation getTextureLocation(HollowCrowned mob) { return SKIN; }
}
