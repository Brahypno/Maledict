package org.brahypno.maledict.client.entity.remnant;

import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.resources.ResourceLocation;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.remnant.MindlessRemnant;

public final class MindlessRemnantRenderer extends MobRenderer<MindlessRemnant, MindlessRemnantModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/mindless_remnant.png");

    public MindlessRemnantRenderer(EntityRendererProvider.Context context) {
        super(context, new MindlessRemnantModel(), 0.46F);
        addLayer(new ItemInHandLayer<>(this, context.getItemInHandRenderer()));
    }

    @Override public ResourceLocation getTextureLocation(MindlessRemnant mob) { return SKIN; }
}
