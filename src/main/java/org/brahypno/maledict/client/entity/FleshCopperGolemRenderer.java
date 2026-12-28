package org.brahypno.maledict.client.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.HumanoidMobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor.ARGB32;
import net.minecraft.util.Mth;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.FleshCopperGolem;

import java.util.Set;

public final class FleshCopperGolemRenderer extends HumanoidMobRenderer<FleshCopperGolem, FleshCopperGolemRenderer.Model> {
    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/flesh_copper_golem.png");

    public FleshCopperGolemRenderer(EntityRendererProvider.Context context) {
        super(context, new Model(), 0.35F);
        addLayer(new CopperLights(this));
    }

    @Override
    protected void scale(FleshCopperGolem golem, PoseStack pose, float partialTick) {
        pose.scale(0.68F, 0.68F, 0.68F);
    }

    @Override
    public ResourceLocation getTextureLocation(FleshCopperGolem golem) {
        return TEXTURE;
    }

    private static final class CopperLights extends RenderLayer<FleshCopperGolem, Model> {
        private static final RenderType WHITE = RenderType.entityCutout(
                ResourceLocation.fromNamespaceAndPath("minecraft", "textures/misc/white.png"));
        private static final Set<Direction> FRONT = Set.of(Direction.NORTH);
        private final ModelPart lights;

        CopperLights(FleshCopperGolemRenderer renderer) {
            super(renderer);
            // Match the two rows of each eye and the eight chest pixels on the base skin.
            var mesh = new MeshDefinition();
            var root = mesh.getRoot();
            for (int row = 0; row < 2; row++) {
                root.addOrReplaceChild("eyes" + row, CubeListBuilder.create()
                        .addBox(-4, -5 + row, -5.01F, 2, 1, 0, FRONT)
                        .addBox(2, -5 + row, -5.01F, 2, 1, 0, FRONT), PartPose.ZERO);
            }
            root.addOrReplaceChild("center", CubeListBuilder.create()
                    .addBox(-1, 4, -3.01F, 2, 1, 0, FRONT), PartPose.ZERO);
            root.addOrReplaceChild("rim", CubeListBuilder.create()
                    .addBox(-1, 3, -3.01F, 2, 1, 0, FRONT)
                    .addBox(-1, 5, -3.01F, 2, 1, 0, FRONT)
                    .addBox(-2, 4, -3.01F, 1, 1, 0, FRONT)
                    .addBox(1, 4, -3.01F, 1, 1, 0, FRONT), PartPose.ZERO);
            lights = LayerDefinition.create(mesh, 16, 16).bakeRoot();
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, FleshCopperGolem golem,
                           float stride, float amount, float partial, float age, float yaw, float pitch) {
            if (golem.isInvisible()) return;
            float health = Mth.clamp(golem.getHealth() / golem.getMaxHealth(), 0, 1);
            boolean critical = health <= 0.25F;
            int eye = golem.isPatrolling() ? 0xCB7C89 : 0xFFF8D2;
            int lower = golem.isPatrolling() ? 0x87213A : 0xFFC47D;
            if (golem.getAttackAnim(partial) > 0) {
                eye = 0xFF5644;
                lower = 0xEE1529;
            } else if (critical) {
                boolean blink = golem.isAlive() && age % 40 < 5;
                eye = blink ? 0xCB7C89 : 0x87213A;
                lower = blink ? 0x87213A : 0x49162C;
            }
            float pulse = critical && golem.isAlive() ? 0.5F - 0.5F * Mth.cos(age * Mth.TWO_PI / 40) : 0;
            int center = coreColor(health, ARGB32.lerp(pulse, 0x87213A, 0xCB7C89), 0xF3B8B6, 0xFFF8D2);
            int rim = coreColor(health, ARGB32.lerp(pulse, 0x49162C, 0x87213A), 0xCB7C89, 0xFFC47D);
            var vertices = buffers.getBuffer(WHITE);
            int overlay = getOverlayCoords(golem, 0);
            pose.pushPose();
            getParentModel().head.translateAndRotate(pose);
            draw("eyes0", pose, vertices, light, overlay, eye);
            draw("eyes1", pose, vertices, light, overlay, lower);
            pose.popPose();
            pose.pushPose();
            getParentModel().body.translateAndRotate(pose);
            draw("center", pose, vertices, light, overlay, center);
            draw("rim", pose, vertices, light, overlay, rim);
            pose.popPose();
        }

        private static int coreColor(float health, int dark, int pink, int warm) {
            return health > 0.5F ? ARGB32.lerp(health * 2 - 1, pink, warm)
                    : ARGB32.lerp(Math.max(0, health * 4 - 1), dark, pink);
        }

        private void draw(String part, PoseStack pose, VertexConsumer vertices, int light, int overlay, int rgb) {
            lights.getChild(part).render(pose, vertices, light, overlay,
                    ARGB32.red(rgb) / 255F, ARGB32.green(rgb) / 255F, ARGB32.blue(rgb) / 255F, 1);
        }
    }

    static final class Model extends HumanoidModel<FleshCopperGolem> {
        private final ModelPart rod;

        Model() {
            super(bake());
            rod = head.getChild("rod");
        }

        private static ModelPart bake() {
            var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0);
            var root = mesh.getRoot();
            root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
            var head = root.addOrReplaceChild("head", CubeListBuilder.create()
                    .texOffs(0, 0).addBox(-6, -10, -5, 12, 10, 10)
                    .texOffs(44, 0).addBox(-1, -5, -8, 2, 5, 3), PartPose.ZERO);
            head.addOrReplaceChild("rod", CubeListBuilder.create()
                    .texOffs(44, 9).addBox(-1, -5, -1, 2, 5, 2)
                    .texOffs(44, 16).addBox(-2, -6, -2, 4, 2, 4), PartPose.offset(0, -10, 0));
            root.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 21)
                    .addBox(-4, 0, -3, 8, 12, 6), PartPose.ZERO);
            for (int side : new int[]{-1, 1}) {
                String prefix = side == -1 ? "right_" : "left_";
                root.addOrReplaceChild(prefix + "arm", CubeListBuilder.create()
                        .texOffs(28, 22).addBox(side - 2, -2, -2, 4, 12, 4)
                        .texOffs(44, 22).addBox(side - 2.5F, 6, -2.5F, 5, 5, 5),
                        PartPose.offset(side * 5, 2, 0));
                root.addOrReplaceChild(prefix + "leg", CubeListBuilder.create()
                        .texOffs(0, 40).addBox(-2, 0, -2, 4, 11, 4)
                        .texOffs(16, 40).addBox(-2, 8, -4, 4, 4, 7),
                        PartPose.offset(side * 2, 12, 0));
            }
            return LayerDefinition.create(mesh, 64, 64).bakeRoot();
        }

        @Override
        public void setupAnim(FleshCopperGolem golem, float stride, float amount, float age, float yaw, float pitch) {
            rightArmPose = golem.getMainHandItem().isEmpty() ? ArmPose.EMPTY : ArmPose.ITEM;
            super.setupAnim(golem, stride, amount, age, yaw, pitch);
            rod.xRot = golem.isPatrolling() ? 0 : -1.35F;
        }
    }
}
