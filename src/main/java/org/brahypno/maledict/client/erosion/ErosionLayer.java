package org.brahypno.maledict.client.erosion;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderStateShard;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.brahypno.maledict.Maledict;

public final class ErosionLayer<T extends LivingEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
    private static final RenderType[] HUMANOID = stages("fracture");
    private static final RenderType[] BRANCHES = stages("branches");

    private static RenderType[] stages(String pattern) {
        return new RenderType[]{Surface.create(pattern, 1), Surface.create(pattern, 2), Surface.create(pattern, 3)};
    }

    private static final class Surface extends RenderStateShard {
        private Surface() {super("erosion", () -> {}, () -> {});}

        private static RenderType create(String pattern, int stage) {
            var texture = ResourceLocation.fromNamespaceAndPath(Maledict.MODID,
                    "textures/entity/erosion/" + pattern + "_" + stage + ".png");
            // The base skin discards transparent texels (e.g. skeleton ribs and hat).
            // Only shade fragments where the animated model actually wrote depth.
            return RenderType.create("maledict_erosion_" + pattern + stage, DefaultVertexFormat.NEW_ENTITY,
                    VertexFormat.Mode.QUADS, 256, false, false, RenderType.CompositeState.builder()
                            .setShaderState(RENDERTYPE_ENTITY_TRANSLUCENT_SHADER)
                            .setTextureState(new TextureStateShard(texture, false, false))
                            .setLightmapState(LIGHTMAP).setOverlayState(OVERLAY)
                            .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                            .setDepthTestState(EQUAL_DEPTH_TEST).setWriteMaskState(COLOR_WRITE)
                            .setCullState(NO_CULL).createCompositeState(false));
        }
    }

    public static <T extends LivingEntity, M extends EntityModel<T>> void attach(LivingEntityRenderer<T, M> renderer) {
        if (net.neoforged.fml.ModList.get().isLoaded("irons_spellbooks")) {
            renderer.addLayer(new ErosionLayer<>(renderer));
        }
    }

    private ErosionLayer(LivingEntityRenderer<T, M> renderer) {
        super(renderer);
    }

    @Override
    public void render(PoseStack pose, MultiBufferSource buffers, int light, T body, float walk,
                       float speed, float partial, float age, float yaw, float pitch) {
        int stage = ErosionEffects.stage(body);
        if (stage <= 0 || body.isInvisible() || !body.isAlive() || body.distanceToSqr(
                net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()) > 32 * 32) return;
        float pulse = Mth.sin((body.tickCount + partial) * .32F + body.getId());
        float alpha = stage >= 3 ? 1 : .66F + .11F * stage + .09F * pulse;
        // The chest sigil assumes a 64x64 humanoid skin. Narrow limbs need branches across the whole UV map.
        M model = getParentModel();
        RenderType[] pattern = model instanceof HumanoidModel<?> && !(model instanceof SkeletonModel<?>)
                ? HUMANOID : BRANCHES;
        buffers = org.brahypno.maledict.compat.irons.DenialSurface.colored(buffers);
        model.renderToBuffer(pose, buffers.getBuffer(pattern[Math.min(stage, 3) - 1]),
                LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, ((int) (alpha * 255) << 24) | 0xFFFFFF);
    }
}
