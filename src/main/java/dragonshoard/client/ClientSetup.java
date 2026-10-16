package dragonshoard.client;

import dragonshoard.DragonsHoard;
//import dragonshoard.client.render.effects.CrystalGrowthLightningFX;
import dragonshoard.gui.SolarPanelScreen;
import dragonshoard.registry.AE2;
//import dragonshoard.registry.Particles;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ModelEvent;
//import net.minecraftforge.client.event.RegisterParticleProvidersEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientSetup {
/*
    @SubscribeEvent
    public static void registerParticleProviders(
            RegisterParticleProvidersEvent event
    ) {
        event.registerSpriteSet(
                Particles.CRYSTAL_GROWTH_LIGHTNING.get(),
                CrystalGrowthLightningFX.Factory::new
        );
    }*/

    @SubscribeEvent
    public static void clientSetup(
            FMLClientSetupEvent event
    ) {
        event.enqueueWork(() -> {
            ItemBlockRenderTypes.setRenderLayer(
                    AE2.CRYSTAL_GROWTH.get(),
                    RenderType.translucent()
            );
        });
    }

    @SubscribeEvent
    public static void registerBlockRenderLayers(
            ModelEvent.RegisterAdditional event
    ) {
        ItemBlockRenderTypes.setRenderLayer(
                AE2.CRYSTAL_GROWTH.get(),
                RenderType.translucent()
        );
    }
    
    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() ->
                MenuScreens.register(
                        AE2.SOLAR_PANEL_MENU.get(),
                        SolarPanelScreen::new));
    }
}