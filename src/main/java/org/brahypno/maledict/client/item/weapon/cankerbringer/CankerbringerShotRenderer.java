package org.brahypno.maledict.client.item.weapon.cankerbringer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sammy.malum.client.RenderUtils;
import com.sammy.malum.client.renderer.entity.FloatingItemEntityRenderer;
import com.sammy.malum.client.renderer.entity.nitrate.AbstractNitrateEntityRenderer;
import com.sammy.malum.common.entity.nitrate.VividNitrateEntity;
import com.sammy.malum.registry.client.MalumRenderTypeTokens;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Fox;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.common.item.weapon.cankerbringer.CankerbringerShotEntity;
import team.lodestar.lodestone.helpers.ColorHelper;
import team.lodestar.lodestone.registry.client.LodestoneRenderTypeRegistry;
import team.lodestar.lodestone.systems.easing.Easing;
import team.lodestar.lodestone.systems.rendering.LodestoneRenderType;
import team.lodestar.lodestone.systems.rendering.VFXBuilders;
import team.lodestar.lodestone.systems.rendering.VFXBuilders.WorldVFXBuilder;

import java.awt.Color;
import java.util.function.Function;

/**
 * 灵火硝石（{@code malum:etheric_nitrate}）的渲染管线原样沿用：同一条浓缩拖尾与同一颗灵光，
 * 只把配色从金黄/品红换成沿拖尾铺开的七彩渐变。
 *
 * <p>拖尾按进度取色（0→1 铺满彩虹），弹体那颗灵光只取 {@code apply(0.0F)} / {@code apply(0.125F)}，
 * 所以颜色函数里还带一个每帧的时间相位，弹体才会跟着时间变色。
 *
 * <p>彩蛋：射弹被标记为狐狸（物品名为「飞狐」/「Fox Pounce」）时，改画一只原版红狐，模型朝向按
 * <b>速度方向</b>（偏航 + 俯仰）摆放，本体与发光叠层共用同一条变换链，避免出现错位的第二只狐狸。
 * 彩蛋只替换外观，不参与任何结算。
 */
public final class CankerbringerShotRenderer extends AbstractNitrateEntityRenderer<CankerbringerShotEntity> {
    private static final float SECONDARY_OFFSET = 0.35F;

    /** 彩蛋外观：狐模型在飞行轨迹上的竖直偏移。 */
    private static final double FOX_VERTICAL_OFFSET = -0.3D;
    private static final float VERTICAL_GRADIENT = 1.8F;
    private static final float TIME_GRADIENT_SPEED = 0.02F;
    /** 拖尾光带的粗细倍率：只影响宽度，亮度仍由可视标量控制。 */
    private static final float TRAIL_THICKNESS = 1.8F;
    /** 彩蛋狐狸的换色速度与色差：快得像廉价 LED 跑色，身上几乎只剩一个纯色。 */
    private static final float FOX_COLOR_SPEED = 0.06F;
    private static final float FOX_GRADIENT = 0.6F;
    private static final float FOX_GLOW_ALPHA = 0.55F;
    /** 纯白遮罩：用来给整只狐狸铺一层加法发光，颜色完全交给顶点色。 */
    private static final ResourceLocation FOX_GLOW_MASK =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png");
    private static final float MIN_SPEED = 1.0E-4F;

    /**
     * 本帧的时间相位，渲染线程独占。
     *
     * <p>拖尾按进度取色（0→1 铺满彩虹），但弹体那颗灵光只取 {@code apply(0.0F)} / {@code apply(0.125F)}，
     * 没有时间项就永远停在同一档。把它加进配色函数，弹体才会跟着时间变色。
     */
    private static float framePhase;

    private static final Function<Float, Color> RAINBOW = progress -> rainbow(progress + framePhase);
    private static final Function<Float, Color> RAINBOW_TRAILING =
            progress -> rainbow(progress + SECONDARY_OFFSET + framePhase);

    private final CankerbringerFoxModel foxModel;
    private Fox poseFox;

    public CankerbringerShotRenderer(EntityRendererProvider.Context context) {
        super(context, RAINBOW, RAINBOW_TRAILING);
        this.foxModel = new CankerbringerFoxModel(context.bakeLayer(ModelLayers.FOX));
    }

    @Override
    public void render(
            CankerbringerShotEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        framePhase = (entity.tickCount + partialTick) * TIME_GRADIENT_SPEED;
        if (!entity.isFoxEgg() || foxOf(entity) == null) {
            renderNitrate(entity, partialTick, poseStack, bufferSource, packedLight);
            return;
        }
        renderFox(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    /**
     * 硝酸弹本体：七彩拖尾光带与灵光核心。
     *
     * <p>光带的粗细单独放大一档（{@link #TRAIL_THICKNESS}），透明度仍由可视标量决定，
     * 所以轨迹更粗但不会更亮；全程只有光，没有烟粒子。
     */
    private void renderNitrate(
            CankerbringerShotEntity entity, float partialTick,
            PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        float effectScalar = entity.getVisualEffectScalar();
        LodestoneRenderType trailType = LodestoneRenderTypeRegistry.ADDITIVE_TEXTURE_TRIANGLE
                .applyAndCache(MalumRenderTypeTokens.CONCENTRATED_TRAIL);
        WorldVFXBuilder builder = VFXBuilders.createWorld().setRenderType(trailType);
        float thickness = effectScalar * TRAIL_THICKNESS;
        RenderUtils.renderEntityTrail(poseStack, builder, entity.trailPointBuilder, entity,
                                      RAINBOW, RAINBOW_TRAILING, thickness, effectScalar, partialTick);
        RenderUtils.renderEntityTrail(poseStack, builder, entity.spinningTrailPointBuilder, entity,
                                      RAINBOW, RAINBOW_TRAILING, thickness, effectScalar, partialTick);
        if (entity.age > 1 && !entity.fadingAway) {
            poseStack.pushPose();
            float glimmerScale = 3.0F * Math.min(1.0F, (float) (entity.age - 2) / 5.0F);
            poseStack.scale(glimmerScale, glimmerScale, glimmerScale);
            FloatingItemEntityRenderer.renderSpiritGlimmer(
                    poseStack, rainbow(framePhase), rainbow(framePhase + SECONDARY_OFFSET), partialTick);
            poseStack.popPose();
        }
    }

    /**
     * 狐狸本体：模型朝向取速度方向，本体与发光叠层共用同一条变换链。
     */
    private void renderFox(
            CankerbringerShotEntity entity, float entityYaw, float partialTick,
            PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        Vec3 motion = entity.getDeltaMovement();
        double horizontal = Math.sqrt(motion.x * motion.x + motion.z * motion.z);
        float yaw = horizontal < MIN_SPEED
                ? entityYaw
                : (float) Math.toDegrees(Math.atan2(-motion.x, motion.z));
        float elevation = horizontal < MIN_SPEED && Math.abs(motion.y) < MIN_SPEED
                ? 0.0F
                : (float) Math.toDegrees(Math.atan2(motion.y, horizontal));

        Fox pose = foxOf(entity);
        foxModel.prepareMobModel(pose, 0.0F, 0.0F, partialTick);
        foxModel.setupAnim(pose, 0.0F, 0.0F, entity.tickCount + partialTick, 0.0F, 0.0F);

        poseStack.pushPose();
        poseStack.translate(0.0D, FOX_VERTICAL_OFFSET, 0.0D);
        // 先按速度方向摆偏航，再在局部坐标里俯仰，最后套原版生物模型的那两条变换。
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - yaw));
        poseStack.mulPose(Axis.XP.rotationDegrees(elevation));
        poseStack.scale(-1.0F, -1.0F, 1.0F);
        poseStack.translate(0.0D, -1.501D, 0.0D);

        RenderType bodyType = CankerbringerFoxModel.FUR;
        float foxPhase = (entity.tickCount + partialTick) * FOX_COLOR_SPEED;
        foxModel.renderToBuffer(
                poseStack, new IridescentVertexConsumer(bufferSource.getBuffer(bodyType), foxPhase, FOX_GRADIENT),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
        if (bufferSource instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch(bodyType);
        }
        RenderType jawType = CankerbringerFoxModel.JAW;
        foxModel.renderJaw(poseStack,
                new IridescentVertexConsumer(bufferSource.getBuffer(jawType), foxPhase, FOX_GRADIENT),
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F);
        if (bufferSource instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch(jawType);
        }
        // 纯白遮罩 + 加法混合：整只狐狸再罩一层跑色的光，读起来就是廉价 LED 彩灯。
        RenderType glowType = RenderType.eyes(FOX_GLOW_MASK);
        VertexConsumer glow = new IridescentVertexConsumer(bufferSource.getBuffer(glowType), foxPhase, 0.0F);
        foxModel.renderToBuffer(
                poseStack, glow,
                packedLight, OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, FOX_GLOW_ALPHA);
        foxModel.renderJaw(poseStack, glow, packedLight, OverlayTexture.NO_OVERLAY, FOX_GLOW_ALPHA);
        if (bufferSource instanceof MultiBufferSource.BufferSource batch) {
            batch.endBatch(glowType);
        }
        poseStack.popPose();
    }

    /**
     * 客户端临时狐狸：只给模型摆姿势用，从不进世界。
     */
    private Fox foxOf(CankerbringerShotEntity entity) {
        Level level = entity.level();
        if (poseFox == null || poseFox.level() != level) {
            poseFox = EntityType.FOX.create(level);
            if (poseFox != null) {
                poseFox.setVariant(Fox.Type.RED);
                poseFox.setIsPouncing(true);
            }
        }
        if (poseFox != null) {
            poseFox.setPos(entity.getX(), entity.getY(), entity.getZ());
            poseFox.tickCount = entity.tickCount;
        }
        return poseFox;
    }

    private static Color rainbow(float progress) {
        return ColorHelper.multicolorLerp(Easing.SINE_IN, wrap(progress), VividNitrateEntity.COLORS);
    }

    private static float wrap(float progress) {
        float wrapped = progress % 1.0F;
        return wrapped < 0.0F ? wrapped + 1.0F : wrapped;
    }

    /**
     * 透传缓冲，只把每次写入的颜色换成虹彩：竖直位置给色相梯度，时间给整体流动。
     */
    private static final class IridescentVertexConsumer implements VertexConsumer {
        private final VertexConsumer delegate;
        private final float phase;
        private final float verticalGradient;
        private float vertexY;

        private IridescentVertexConsumer(VertexConsumer delegate, float phase, float verticalGradient) {
            this.delegate = delegate;
            this.phase = phase;
            this.verticalGradient = verticalGradient;
        }

        @Override
        public VertexConsumer vertex(double x, double y, double z) {
            this.vertexY = (float) y;
            delegate.vertex(x, y, z);
            return this;
        }

        @Override
        public VertexConsumer color(int red, int green, int blue, int alpha) {
            Color color = rainbow(this.phase + this.vertexY * this.verticalGradient);
            delegate.color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
            return this;
        }

        @Override
        public VertexConsumer uv(float u, float v) {
            delegate.uv(u, v);
            return this;
        }

        @Override
        public VertexConsumer overlayCoords(int u, int v) {
            delegate.overlayCoords(u, v);
            return this;
        }

        @Override
        public VertexConsumer uv2(int u, int v) {
            delegate.uv2(u, v);
            return this;
        }

        @Override
        public VertexConsumer normal(float x, float y, float z) {
            delegate.normal(x, y, z);
            return this;
        }

        @Override
        public void endVertex() {
            delegate.endVertex();
        }

        @Override
        public void defaultColor(int red, int green, int blue, int alpha) {
            delegate.defaultColor(red, green, blue, alpha);
        }

        @Override
        public void unsetDefaultColor() {
            delegate.unsetDefaultColor();
        }
    }
}
