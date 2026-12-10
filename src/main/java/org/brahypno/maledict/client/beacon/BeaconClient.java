package org.brahypno.maledict.client.beacon;

import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import org.brahypno.maledict.common.beacon.BeaconMenu;
import org.brahypno.maledict.common.beacon.BlightedBeacon;
import org.brahypno.maledict.registry.MaledictBlockEntities;

public final class BeaconClient {
    private static final ResourceLocation BEAM = ResourceLocation.withDefaultNamespace("textures/entity/beacon_beam.png");
    private static final int COLOR = 0xFFC294ED;

    public static void registerScreen(RegisterMenuScreensEvent event) {
        event.register(BeaconMenu.TYPE.get(), BeaconScreen::new);
    }

    public static void registerRenderer(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MaledictBlockEntities.BLIGHTED_BEACON.get(), context -> new BeamRenderer());
    }

    private static final class BeamRenderer implements BlockEntityRenderer<BlightedBeacon> {
        @Override
        public void render(BlightedBeacon beacon, float tick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
            if (beacon.beam > 0 && beacon.getLevel() != null) {
                BeaconRenderer.renderBeaconBeam(pose, buffers, BEAM, tick, 1.0F, beacon.getLevel().getGameTime(),
                        1, beacon.beam, COLOR, 0.15F, 0.21F);
            }
        }

        @Override
        public AABB getRenderBoundingBox(BlightedBeacon beacon) {
            return new AABB(beacon.getBlockPos()).expandTowards(0, beacon.beam, 0);
        }
    }

    private BeaconClient() {}
}
