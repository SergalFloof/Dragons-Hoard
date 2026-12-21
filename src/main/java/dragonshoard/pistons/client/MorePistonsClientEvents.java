package dragonshoard.pistons.client;

import dragonshoard.pistons.MorePistons;
import dragonshoard.pistons.client.renderer.MorePistonsMovingRenderer;
import dragonshoard.pistons.init.ModBlockEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

@Mod.EventBusSubscriber(
        modid = MorePistons.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class MorePistonsClientEvents {

    @SubscribeEvent
    public static void registerRenderers(
            EntityRenderersEvent.RegisterRenderers event) {

        event.registerBlockEntityRenderer(
                ModBlockEntities.MORE_PISTONS.get(),
                MorePistonsMovingRenderer::new
        );
    }
}