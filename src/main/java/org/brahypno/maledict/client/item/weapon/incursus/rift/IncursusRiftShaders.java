package org.brahypno.maledict.client.item.weapon.incursus.rift;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.brahypno.maledict.Maledict;
import org.slf4j.Logger;

import java.io.IOException;

/**
 * 星空裂隙 core shader 的注册与 uniform 下发。
 *
 * <p>Forge 的该事件只在 MOD 总线上触发，而且资源重载时会重新触发一次并换掉实例，
 * 所以这里不缓存构造出来时的对象，只保存加载回调交付的那一个。
 */
@Mod.EventBusSubscriber(modid = Maledict.MODID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class IncursusRiftShaders {
    public static final ResourceLocation RIFT_SHADER =
            ResourceLocation.fromNamespaceAndPath(Maledict.MODID, "incursus_rift");

    private static final String UNIFORM_TIME = "RiftTime";
    private static final String UNIFORM_WIDEN = "RiftWiden";
    private static final String UNIFORM_STARS = "RiftStars";
    private static final String UNIFORM_CAMERA = "RiftCam";
    private static final String UNIFORM_ARC = "RiftArc";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final long STARTED_NANOS = System.nanoTime();

    private static volatile ShaderInstance instance;
    private static volatile boolean failed;

    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) {
        try {
            ShaderInstance shader = new ShaderInstance(
                    event.getResourceProvider(), RIFT_SHADER, DefaultVertexFormat.POSITION_COLOR_TEX);
            // GLSL 编译失败时 ShaderInstance 不抛异常，而是把对应 Program 留成 null；
            // 这种半成品注册进去只会在链接/绘制阶段炸掉，所以这里提前判掉。
            if (shader.getVertexProgram() == null || shader.getFragmentProgram() == null){
                instance = null;
                failed = true;
                LOGGER.error("Incursus rift shader {} did not compile; see the shader log above. "
                             + "Falling back to the plain textured path.", RIFT_SHADER);
                shader.close();
                return;
            }
            event.registerShader(shader, loaded -> {
                if (failed){
                    LOGGER.info("Incursus rift shader {} loaded after an earlier failure.", loaded.getName());
                }
                instance = loaded;
                failed = false;
                // 换过实例后旧 RenderType 里缓存的 ShaderStateShard 必须重算。
                IncursusRiftRenderTypes.invalidate();
            });
        }
        catch (IOException exception) {
            // Shader 资源坏了不该拖垮整个客户端：标记失败后由调用方退回原版 position_tex_color。
            instance = null;
            failed = true;
            LOGGER.error("Incursus rift shader {} failed to load; falling back to the plain textured path.",
                         RIFT_SHADER, exception);
        }
    }

    public static boolean available() {
        return instance != null;
    }

    // Render layers can flush at different times. Set uniforms when each layer binds the shader.
    public static ShaderInstance shaderForDraw(float widen, float stars, int frame) {
        ShaderInstance shader = instance;
        if (shader != null) {
            var camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
            shader.safeGetUniform(UNIFORM_TIME).set((System.nanoTime() - STARTED_NANOS) / 1.0E9F);
            shader.safeGetUniform(UNIFORM_WIDEN).set(widen);
            shader.safeGetUniform(UNIFORM_STARS).set(stars);
            shader.safeGetUniform(UNIFORM_CAMERA).set((float) camera.x, (float) camera.y, (float) camera.z);
            // Center angle, half sweep (radians), radius and half thickness (UV).
            // The last two batches share the same trailing slash.
            var arc = shader.safeGetUniform(UNIFORM_ARC);
            switch (frame) {
                case 0 -> arc.set(-0.74F, 1.22F, 0.420F, 0.049F);
                case 1 -> arc.set(0.02F, 1.02F, 0.422F, 0.041F);
                case 2 -> arc.set(1.16F, 0.72F, 0.423F, 0.031F);
                default -> arc.set(1.80F, 0.43F, 0.430F, 0.014F);
            }
        }
        return shader;
    }

    private IncursusRiftShaders() {
    }
}
