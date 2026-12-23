package org.brahypno.maledict.client.entity.ossiferous;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.phys.Vec3;
import net.minecraft.client.model.SkeletonModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.entity.ossiferous.BoneArrow;
import org.brahypno.maledict.common.entity.ossiferous.Ossiferous;
import org.brahypno.maledict.common.entity.ossiferous.OssiferousVariant;
import org.brahypno.maledict.common.entity.proliferant.Proliferation;
import org.brahypno.maledict.registry.MaledictEntities;

public final class OssiferousRenderer extends MobRenderer<Ossiferous, OssiferousModel> {
    private static final java.util.Map<OssiferousVariant, ResourceLocation> SKINS = textures("ossiferous");

    private static java.util.Map<OssiferousVariant, ResourceLocation> textures(String name) {
        var textures = new java.util.EnumMap<OssiferousVariant, ResourceLocation>(OssiferousVariant.class);
        for (var variant : OssiferousVariant.values()) {
            textures.put(variant, texture(variant == OssiferousVariant.COMMON ? name : name + "_" + variant.id));
        }
        return textures;
    }

    private static ResourceLocation texture(String name) {
        return ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/entity/" + name + ".png");
    }

    public OssiferousRenderer(EntityRendererProvider.Context context) {
        super(context, new OssiferousModel(), 0.78F);
    }

    @Override public ResourceLocation getTextureLocation(Ossiferous mob) { return SKINS.get(mob.variant()); }

    public static final class Arrow extends ArrowRenderer<BoneArrow> {
        private static final java.util.Map<OssiferousVariant, ResourceLocation> SPIKES = textures("bone_spike");
        private static final ResourceLocation ARROW = texture("bone_arrow");

        public Arrow(EntityRendererProvider.Context context) {
            super(context);
        }

        @Override
        public ResourceLocation getTextureLocation(BoneArrow arrow) {
            return arrow.isSpike() ? SPIKES.get(arrow.variant()) : ARROW;
        }
    }

    public static <T extends AbstractSkeleton> void addGrowth(SkeletonRenderer<T> renderer) {
        renderer.addLayer(new Growth<>(renderer));
    }

    public static final class Growth<T extends AbstractSkeleton> extends RenderLayer<T, SkeletonModel<T>> {
        private final ModelPart parts;

        public Growth(SkeletonRenderer<T> renderer) {
            super(renderer);
            MeshDefinition mesh = new MeshDefinition();
            var root = mesh.getRoot();
            root.addOrReplaceChild("spine", OssiferousModel.spike(), PartPose.offsetAndRotation(0, 6, 3, -0.91F, 0, 0));
            root.addOrReplaceChild("joint", CubeListBuilder.create().texOffs(54, 0)
                    .addBox(-1, -4, -1, 2, 4, 2).texOffs(63, 0).addBox(-0.5F, -7, -0.5F, 1, 3, 1),
                    PartPose.offsetAndRotation(0, 5, 0.5F, -0.8F, 0, 0));
            var ribs = CubeListBuilder.create();
            for (int sign : new int[]{1, -1}) {
                for (int i = 0; i < 3; i++) {
                    ribs.texOffs(0, 40).addBox(sign < 0 ? -5 : 0, 1 + i * 3, -3, 5, 3, 2);
                }
                root.addOrReplaceChild("limb" + sign, OssiferousModel.spike(),
                        PartPose.offsetAndRotation(4 * sign, 4, 2, -2.35F, 0, sign * 0.74F));
            }
            root.addOrReplaceChild("ribs", ribs, PartPose.ZERO);
            parts = LayerDefinition.create(mesh, 128, 64).bakeRoot();
        }

        @Override
        public void render(PoseStack pose, MultiBufferSource buffers, int light, T entity, float walk,
                           float speed, float partial, float age, float yaw, float pitch) {
            int stage = Proliferation.stage(entity);
            if (stage == 0 || entity.isInvisible() || Proliferation.mutation(entity) != MaledictEntities.OSSIFEROUS.get()) return;
            var model = getParentModel();
            var vertices = buffers.getBuffer(RenderType.entityCutout(SKINS.get(OssiferousVariant.COMMON)));
            int overlay = LivingEntityRenderer.getOverlayCoords(entity, 0);
            pose.pushPose();
            model.body.translateAndRotate(pose);
            parts.getChild("spine").render(pose, vertices, light, overlay);
            if (stage == 2) {
                parts.getChild("ribs").render(pose, vertices, light, overlay);
                parts.getChild("limb1").render(pose, vertices, light, overlay);
                parts.getChild("limb-1").render(pose, vertices, light, overlay);
            }
            pose.popPose();
            ModelPart joint = parts.getChild("joint");
            for (int side = 0; side < 2; side++) {
                pose.pushPose();
                (side == 0 ? model.leftArm : model.rightArm).translateAndRotate(pose);
                joint.zRot = side == 0 ? 0.94F : -0.94F;
                joint.render(pose, vertices, light, overlay);
                pose.popPose();
            }
        }
    }

    @Override
    public net.minecraft.world.phys.Vec3 getRenderOffset(Ossiferous mob, float partial) {
        return org.brahypno.maledict.client.erosion.ErosionEffects.riseOffset(mob, partial);
    }
}
