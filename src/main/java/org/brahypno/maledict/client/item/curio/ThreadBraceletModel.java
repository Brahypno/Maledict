package org.brahypno.maledict.client.item.curio;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.brahypno.maledict.Maledict;
import org.brahypno.maledict.common.item.curio.PuppetThreads;
import org.joml.Vector3f;

import java.util.Map;

/** Four texels per skin pixel. +Y points toward the fingers, -Z out of the wrist. */
final class ThreadBraceletModel {
    private static final RenderType MATERIAL = RenderType.entityCutoutNoCull(
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "textures/curio/crimsonthread_cuff.png"));
    private static final ModelPart CLASSIC = band(18, 0);
    private static final ModelPart SLIM = band(14, 28);

    // Adjacent cross sections share their vertices and planar UVs. The copper splits
    // only beyond the stone, where the two sides taper and curl toward the silk.
    private record Section(float y, float outer, float inner, float height) {}

    private static final Section[] BEZEL = {
            new Section(-5, 2.5F, 0, 10.5F),
            new Section(-2.5F, 6, 0, 10.5F),
            new Section(1.5F, 6, 0, 10.5F),
            new Section(3, 5.25F, 0, 10.5F),
            new Section(4, 4.5F, 2, 11),
            new Section(5, 3.5F, 1.75F, 11.5F),
            new Section(6.5F, 1.15F, 1.15F, 12)
    };
    private static final float CROWN = 11.75F;
    private static final Section[] RUBY = {
            new Section(-3.5F, 1.5F, 0, 10.8F),
            new Section(-1.5F, 4, 0, CROWN),
            new Section(1, 4, 0, CROWN),
            new Section(3, 1.5F, 0, 10.8F)
    };

    private static ModelPart band(int width, int v) {
        return new ModelPart(CubeListBuilder.create().texOffs(0, v).addBox(-width / 2F, -4, -9, width, 8, 18,
                new CubeDeformation(0.2F, 0, 0.2F)).getCubes().stream().map(c -> c.bake(128, 128)).toList(), Map.of());
    }

    static Vec3 draw(PoseStack pose, MultiBufferSource buffers, boolean slim, float age, int light) {
        VertexConsumer out = buffers.getBuffer(MATERIAL);
        int copper = LightTexture.pack(Math.max(8, LightTexture.block(light)), LightTexture.sky(light));
        int glow = 12 + Math.round(3 * Math.max(0, 1 - Math.abs(age - PuppetThreads.STRIKE) / 5));
        int ruby = LightTexture.pack(Math.max(glow, LightTexture.block(light)), LightTexture.sky(light));
        pose.pushPose();
        pose.scale(0.25F, 0.25F, 0.25F);
        (slim ? SLIM : CLASSIC).render(pose, out, light, OverlayTexture.NO_OVERLAY);
        new Setting(pose.last(), out, copper, 9, 8).draw(BEZEL);
        new Setting(pose.last(), out, ruby, 10.5F, 24).draw(RUBY);
        Vec3 tip = new Vec3(pose.last().pose().transformPosition(new Vector3f(0, 1f / 16, -CROWN / 16)));
        pose.popPose();
        return tip;
    }

    private record Setting(PoseStack.Pose pose, VertexConsumer out, int light, float base, int u) {
        void draw(Section[] shape) {
            for (int sign = -1; sign <= 1; sign += 2) {
                Section a = shape[0];
                wall(a, 0, a, sign * a.outer);
                for (int i = 1; i < shape.length; i++) {
                    Section b = shape[i];
                    float ax = sign * a.outer, bx = sign * b.outer;
                    float ai = sign * a.inner, bi = sign * b.inner;
                    face(ai, a.y, a.height);
                    face(ax, a.y, a.height);
                    face(bx, b.y, b.height);
                    face(bi, b.y, b.height);
                    wall(a, ax, b, bx);
                    if (ai != 0 || bi != 0) wall(b, bi, a, ai);
                    if (a.y < -4 || b.y > 4) {
                        face(ai, a.y, base);
                        face(bi, b.y, base);
                        face(bx, b.y, base);
                        face(ax, a.y, base);
                    }
                    a = b;
                }
                if (a.inner < a.outer) wall(a, sign * a.outer, a, sign * a.inner);
            }
        }

        private void wall(Section a, float ax, Section b, float bx) {
            vertex(ax, a.y, a.height, u, 72);
            vertex(bx, b.y, b.height, u, 72);
            vertex(bx, b.y, base, u, 72 + b.height - base);
            vertex(ax, a.y, base, u, 72 + a.height - base);
        }

        private void face(float x, float y, float height) {
            vertex(x, y, height, u + x, 64 + y);
        }

        private void vertex(float x, float y, float height, float texU, float texV) {
            out.vertex(pose.pose(), x / 16, y / 16, -height / 16).color(255, 255, 255, 255)
                    .uv(texU / 128, texV / 128).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(light)
                    .normal(pose.normal(), 0, 0, -1).endVertex();
        }
    }

    private ThreadBraceletModel() {}
}
