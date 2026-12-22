package org.brahypno.maledict.client.realm;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.Heightmap;
import org.brahypno.maledict.common.realm.BlightedRealm;

final class BlightedSnowfallRenderer {
    private static final ResourceLocation RAIN_TEXTURE = ResourceLocation.withDefaultNamespace("textures/environment/rain.png");

    static void render(ClientLevel level, int ticks, float partialTick, LightTexture lightTexture,
                       double camX, double camY, double camZ) {
        float strength = level.getRainLevel(partialTick);
        if (strength <= 0 || !BlightedRealm.is(level)) return;

        int radius = Minecraft.useFancyGraphics() ? 10 : 5;
        int centerX = Mth.floor(camX);
        int centerY = Mth.floor(camY);
        int centerZ = Mth.floor(camZ);
        var column = new BlockPos.MutableBlockPos();
        var tesselator = Tesselator.getInstance();

        lightTexture.turnOnLightLayer();
        RenderSystem.disableCull();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.setShader(GameRenderer::getParticleShader);
        RenderSystem.setShaderTexture(0, RAIN_TEXTURE);
        try {
            var buffer = tesselator.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.PARTICLE);
            for (int z = centerZ - radius; z <= centerZ + radius; z++) {
                for (int x = centerX - radius; x <= centerX + radius; x++) {
                    double dx = x + 0.5 - camX;
                    double dz = z + 0.5 - camZ;
                    double distance = Math.sqrt(dx * dx + dz * dz);
                    if (distance >= radius || !level.hasChunk(x >> 4, z >> 4)) continue;

                    int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                    int bottom = Math.max(ground, centerY - radius);
                    int top = Math.min(level.getMaxBuildHeight(), centerY + radius);
                    if (bottom >= top) continue;
                    column.set(x, Math.max(bottom, centerY), z);
                    var biome = level.getBiome(column);
                    if (!biome.is(BlightedRealm.SNOWFIELDS)
                            || biome.value().getPrecipitationAt(column) != Biome.Precipitation.SNOW) continue;

                    double halfWidth = distance > 0.01 ? 0.42 / distance : 0;
                    double sideX = -dz * halfWidth;
                    double sideZ = dx * halfWidth;
                    float alpha = (float) (strength * (0.70 - 0.46 * distance / radius));
                    int timeOffset = (int) Mth.getSeed(x, 0, z);
                    float topV = bottom * 0.24F - (((ticks + timeOffset) & 63) + partialTick) / 16.0F;
                    float bottomV = topV + (top - bottom) * 0.24F;
                    int ambient = LevelRenderer.getLightColor(level, column);
                    int light = LightTexture.pack(Math.max(6, LightTexture.block(ambient)), LightTexture.sky(ambient));
                    double drift = (top - bottom) * 0.045;
                    vertex(buffer, dx - sideX + drift, top - camY, dz - sideZ, 0, topV, alpha, light);
                    vertex(buffer, dx + sideX + drift, top - camY, dz + sideZ, 1, topV, alpha, light);
                    vertex(buffer, dx + sideX, bottom - camY, dz + sideZ, 1, bottomV, alpha, light);
                    vertex(buffer, dx - sideX, bottom - camY, dz - sideZ, 0, bottomV, alpha, light);
                }
            }
            var mesh = buffer.build();
            if (mesh != null) com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(mesh);
        } finally {
            RenderSystem.enableCull();
            RenderSystem.disableBlend();
            RenderSystem.depthMask(true);
            lightTexture.turnOffLightLayer();
        }
    }

    private static void vertex(BufferBuilder buffer, double x, double y, double z, float u, float v, float alpha, int light) {
        buffer.addVertex((float)x, (float)y, (float)z).setUv(u, v).setColor(0.91F, 0.12F, 0.22F, alpha).setLight(light);
    }

    private BlightedSnowfallRenderer() {
    }
}
