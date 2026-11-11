package forestry.energy.proxy;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import forestry.core.blocks.MachinePropertiesTesr;
import forestry.core.config.Constants;
import forestry.core.tiles.TileEngine;
import forestry.energy.blocks.BlockTypeEngine;
import forestry.energy.render.RenderEngine;
import forestry.registration.BlockEntityRegistration;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(
        modid = Constants.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public class ProxyEnergyClient extends ProxyEnergy {

    @Override
    public <T extends TileEngine> void setRenderDefaultEngine(
            MachinePropertiesTesr<T> machineProperties,
            String gfxBase) {

        machineProperties.setRenderer(
                context -> new RenderEngine<>(context, gfxBase)
        );
    }

    @SubscribeEvent
    public static void registerEngineRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.PEAT_ENGINE.get(),
                context -> new RenderEngine<>(context, "textures/block/engine_copper_")
        );
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.BIOGAS_ENGINE.get(),
                context -> new RenderEngine<>(context, "textures/block/engine_bronze_")
        );
        event.registerBlockEntityRenderer(
                BlockEntityRegistration.CLOCKWORK_ENGINE.get(),
                context -> new RenderEngine<>(context, "textures/block/engine_clock_")
        );
    }
}
