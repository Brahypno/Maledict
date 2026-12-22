package org.brahypno.maledict.client.entity.manylimb;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.manylimb.Manylimb;
import org.brahypno.maledict.common.entity.proliferant.Proliferation;
import org.brahypno.maledict.registry.MaledictEntities;

public final class ManylimbRenderer extends MobRenderer<Manylimb, ManylimbModel> {
    private static final ResourceLocation SKIN =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/manylimb.png");

    public ManylimbRenderer(EntityRendererProvider.Context context) {
        super(context, new ManylimbModel(), 0.7F);
        addLayer(new RenderLayer<>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, Manylimb mob, float walk,
                               float speed, float partial, float age, float yaw, float pitch) {
                if (mob.isInvisible()) return;
                pose.pushPose();
                getParentModel().root().translateAndRotate(pose);
                getParentModel().membrane.render(pose,
                        buffers.getBuffer(RenderType.entityTranslucent(SKIN)), light, getOverlayCoords(mob, 0));
                pose.popPose();
            }
        });
    }

    @Override public ResourceLocation getTextureLocation(Manylimb mob) { return SKIN; }

    public static final class Growth {
        private final ModelPart parts;

        public Growth() {
            var mesh = new MeshDefinition();
            var base = mesh.getRoot();
            base.addOrReplaceChild("eyes", ManylimbModel.eyes(), PartPose.offset(0, 10, 6));
            for (int s : new int[]{-1, 1}) {
                var leg = base.addOrReplaceChild("leg" + s, ManylimbModel.limb(),
                        PartPose.offsetAndRotation(3 * s, 13, 3, 0, -s * 0.6F, s * 0.85F));
                leg.addOrReplaceChild("tip", ManylimbModel.claw(),
                        PartPose.offsetAndRotation(0, -6, 0, 0, 0, -s * 1.8F));
            }
            parts = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        }

        public <T extends Mob, M extends EntityModel<T>> void attach(MobRenderer<T, M> renderer) {
            renderer.addLayer(new RenderLayer<T, M>(renderer) {
                @Override
                public void render(PoseStack pose, MultiBufferSource buffers, int light, T mob, float walk,
                                   float speed, float partial, float age, float yaw, float pitch) {
                    if (mob.isInvisible() || Proliferation.mutation(mob) != MaledictEntities.MANYLIMB.get()) return;
                    int stage = Proliferation.stage(mob);
                    if (stage > 0) draw(pose, buffers, light, mob, walk, speed, age, stage);
                }
            });
        }

        private void draw(PoseStack pose, MultiBufferSource buffers, int light, Mob mob, float walk,
                          float speed, float age, int stage) {
            float wave = Mth.sin(age * 0.15F) * 0.12F + Mth.sin(walk) * speed * 0.3F;
            parts.getChild("leg1").visible = parts.getChild("leg-1").visible = stage == 2;
            parts.getChild("leg1").zRot = 0.85F + wave;
            parts.getChild("leg-1").zRot = -0.85F + wave;
            parts.render(pose, buffers.getBuffer(RenderType.entityCutout(SKIN)), light,
                    LivingEntityRenderer.getOverlayCoords(mob, 0));
        }
    }
}
