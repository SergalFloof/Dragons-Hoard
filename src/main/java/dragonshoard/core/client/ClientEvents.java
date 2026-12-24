
package dragonshoard.core.client;

import dragonshoard.DragonsHoard;
import dragonshoard.misc.pump.render.RenderPump;
import dragonshoard.registry.BlockEntityReg;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {
        event.registerBlockEntityRenderer(
                BlockEntityReg.PUMP.get(),
                RenderPump::new
        );
    }
}
