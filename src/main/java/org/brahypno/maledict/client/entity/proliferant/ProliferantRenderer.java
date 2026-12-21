package org.brahypno.maledict.client.entity.proliferant;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.client.erosion.ErosionEffects;
import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.ZombieModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.AbstractZombieRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.monster.Zombie;
import org.brahypno.maledict.common.entity.proliferant.Proliferant;
import org.brahypno.maledict.common.entity.proliferant.Proliferation;
import org.brahypno.maledict.registry.MaledictEntities;

public final class ProliferantRenderer extends MobRenderer<Proliferant, ProliferantRenderer.Model> {
    private static final ResourceLocation SKIN = ResourceLocation.fromNamespaceAndPath("maledict",
            "textures/entity/proliferant.png");

    @Override
    public Vec3 getRenderOffset(Proliferant mob, float partial) {
        return ErosionEffects.riseOffset(mob, partial);
    }

    public ProliferantRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(), 0.55F);
    }

    @Override
    public ResourceLocation getTextureLocation(Proliferant mob) {
        return SKIN;
    }

    private static CubeListBuilder growth() {
        return CubeListBuilder.create().texOffs(48, 0).addBox(-4, -4, -3, 7, 7, 7)
                .texOffs(80, 0).addBox(-5, -2, -4, 4, 5, 4);
    }

    public static <T extends Zombie, M extends ZombieModel<T>> void addGrowth(AbstractZombieRenderer<T, M> renderer) {
        renderer.addLayer(new GrowthLayer<>(renderer));
    }

    private static final class GrowthLayer<T extends Zombie, M extends ZombieModel<T>> extends RenderLayer<T, M> {
        private final ModelPart parts;

        public GrowthLayer(AbstractZombieRenderer<T, M> parent) {
            super(parent);
            MeshDefinition mesh = new MeshDefinition();
            mesh.getRoot().addOrReplaceChild("arm", growth(), PartPose.offsetAndRotation(-1, 2, 0, 0, 0, -0.2F));
            mesh.getRoot().addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-5, -1, -3, 10, 12, 7), PartPose.ZERO);
            parts = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T mob, float walk,
                           float speed, float partial, float time, float yaw, float pitch) {
            int stage = Proliferation.stage(mob);
            if (stage == 0 || mob.isInvisible() || Proliferation.mutation(mob) != MaledictEntities.PROLIFERANT.get()) return;
            for (int i = 0; i < stage; i++) {
                pose.pushPose();
                (i == 0 ? getParentModel().rightArm : getParentModel().body).translateAndRotate(pose);
                parts.getChild(i == 0 ? "arm" : "body").render(pose, buffers.getBuffer(RenderType.entityCutout(SKIN)),
                        light, OverlayTexture.NO_OVERLAY);
                pose.popPose();
            }
        }
    }

    static final class Model extends HierarchicalModel<Proliferant> {
        private final ModelPart root, chest, skull, jaw, club, arm, right, left, hand;

        Model() {
            MeshDefinition mesh = new MeshDefinition();
            var base = mesh.getRoot();
            // Only the final form loses the shirt hem. The zombie layer keeps the full torso tile.
            var body = base.addOrReplaceChild("chest", CubeListBuilder.create().texOffs(0, 0)
                    .addBox(-5, -12, -3, 10, 9, 7)
                    .texOffs(0, 2).addBox(-5, -3, -3, 10, 3, 7)
                    .texOffs(36, 18).addBox(-6, -15, 0, 9, 10, 6), PartPose.offset(0, 13, 0));
            var head = body.addOrReplaceChild("skull", CubeListBuilder.create().texOffs(0, 20)
                    .addBox(-4, -6, -6, 8, 6, 8), PartPose.offset(1, -11, -3));
            head.addOrReplaceChild("jaw", CubeListBuilder.create().texOffs(0, 35)
                    .addBox(-4, 0, -7, 8, 3, 7), PartPose.offset(0, 0, 1));
            var shoulder = body.addOrReplaceChild("club", growth().texOffs(70, 18)
                    .addBox(-3, 2, -3, 6, 7, 6), PartPose.offset(-7, -11, 0));
            shoulder.addOrReplaceChild("hand", CubeListBuilder.create().texOffs(32, 36)
                    .addBox(-4, -1, -4, 8, 10, 8).texOffs(100, 0)
                    .addBox(-3, 9, -3, 2, 3, 2).texOffs(100, 0).addBox(1, 9, -3, 2, 2, 2),
                    PartPose.offset(0, 8, 0));
            body.addOrReplaceChild("arm", CubeListBuilder.create().texOffs(71, 19)
                    .addBox(-2, -2, -2, 5, 4, 5)
                    .texOffs(96, 20).addBox(-2, 2, -2, 5, 12, 5), PartPose.offset(6, -10, 0));
            for (int sign : new int[]{-1, 1}) {
                int exposed = sign < 0 ? 7 : 3;
                base.addOrReplaceChild(sign < 0 ? "right" : "left", CubeListBuilder.create()
                        .texOffs(sign < 0 ? 37 : 50, sign < 0 ? 19 : 2)
                        .addBox(-2.5F, 0, -2, 5, exposed, 5)
                        .texOffs(sign < 0 ? 68 : 92, 40 + exposed)
                        .addBox(-2.5F, exposed, -2, 5, 11 - exposed, 5),
                        PartPose.offset(sign * 2.55F, 13, 0));
            }
            root = LayerDefinition.create(mesh, 128, 64).bakeRoot();
            chest = root.getChild("chest");
            skull = chest.getChild("skull");
            jaw = skull.getChild("jaw");
            club = chest.getChild("club");
            hand = club.getChild("hand");
            arm = chest.getChild("arm");
            right = root.getChild("right");
            left = root.getChild("left");
        }

        @Override public ModelPart root() { return root; }

        @Override
        public void setupAnim(Proliferant mob, float walk, float speed, float time, float yaw, float pitch) {
            float breath = Mth.sin(time * 0.13F);
            float step = Mth.cos(walk * 0.65F) * speed;
            float elapsed = Proliferant.WINDUP + 6 - mob.attackTicks + time - mob.tickCount;
            float raise = mob.attackTicks == 0 ? 0 : Mth.clamp(elapsed / 9, 0, 1);
            float slam = Mth.clamp((elapsed - 9) / 3, 0, 1);
            float recover = Mth.clamp((elapsed - 12) / 6, 0, 1);
            float force = raise * (1 - recover);
            float chew = mob.feedingTicks > 0 ? Math.abs(Mth.sin(time * 0.6F)) : 0;
            right.xRot = step;
            left.xRot = -step;
            chest.xRot = 0.34F + 0.035F * breath + force * (0.88F * slam - 0.32F) + chew * 0.26F;
            chest.zRot = -0.09F + step * 0.1F;
            chest.yRot = step * 0.22F + force * (0.4F - slam * 0.8F);
            skull.xRot = pitch * Mth.DEG_TO_RAD - chest.xRot * 0.8F + chew * 0.45F;
            skull.yRot = yaw * Mth.DEG_TO_RAD * 0.8F;
            jaw.xRot = 0.13F + breath * 0.08F + force * 0.48F + chew * 0.6F;
            club.xRot = -0.55F - step * 0.55F + force * (-2.6F + slam * 2.25F);
            club.zRot = 0.19F + breath * 0.04F;
            hand.xRot = -0.22F - force * 0.28F;
            arm.xRot = -0.85F + step * 0.8F - chew;
            arm.zRot = -0.14F;
        }
    }
}
