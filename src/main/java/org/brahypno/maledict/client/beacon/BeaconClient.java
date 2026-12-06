package org.brahypno.maledict.client.beacon;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.blockentity.BeaconRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.brahypno.maledict.common.beacon.BeaconMenu;
import org.brahypno.maledict.registry.MaledictBlockEntities;

@Mod.EventBusSubscriber(modid="maledict",bus=Mod.EventBusSubscriber.Bus.MOD,value=Dist.CLIENT)
public final class BeaconClient {
    private static final ResourceLocation BEAM = ResourceLocation.fromNamespaceAndPath("minecraft","textures/entity/beacon_beam.png");
    private static final float[] COLOR = {0.76F,0.58F,0.93F};
    public static void afterglow(int rate) {
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if (player!=null) player.getPersistentData().putInt(org.brahypno.maledict.common.beacon.BeaconPowers.AFTERGLOW_RATE,rate);
    }
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> MenuScreens.register(BeaconMenu.TYPE.get(),BeaconScreen::new));
    }
    @SubscribeEvent public static void renderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(MaledictBlockEntities.BLIGHTED_BEACON.get(),context -> (beacon,tick,pose,buffers,light,overlay) -> {
            if (beacon.beam>0) BeaconRenderer.renderBeaconBeam(pose,buffers,BEAM,tick,1,beacon.getLevel().getGameTime(),
                    1,beacon.beam,COLOR,0.15F,0.21F);
        });
    }
}
