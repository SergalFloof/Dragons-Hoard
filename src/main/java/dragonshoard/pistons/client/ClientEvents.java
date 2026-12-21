package dragonshoard.pistons.client;

import dragonshoard.DragonsHoard;
import dragonshoard.pistons.client.renderer.MultiPistonRenderer;
import dragonshoard.registry.BlockEntitieReg;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.EntityRenderersEvent;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ClientEvents {

    @SubscribeEvent
    public static void registerRenderers(
            EntityRenderersEvent.RegisterRenderers event) {

        event.registerBlockEntityRenderer(
                BlockEntitieReg.PISTONS.get(),
                MultiPistonRenderer::new
        );
    }
}