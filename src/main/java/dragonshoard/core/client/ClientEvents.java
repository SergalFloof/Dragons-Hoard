package dragonshoard.core.client;

import dragonshoard.DragonsHoard;
import dragonshoard.api.pipes.core.PipeApiClient;
import dragonshoard.misc.pipes.client.PipeRegistryClient;
import dragonshoard.misc.pipes.client.PipeBlockColours;
import dragonshoard.misc.facades.client.FacadeItemColours;
import dragonshoard.registry.BlockReg;
import dragonshoard.registry.FacadeItems;
import dragonshoard.misc.pipes.client.model.key.KeyPlugBlocker;
import dragonshoard.misc.facades.client.model.key.KeyPlugFacade;
import dragonshoard.misc.facades.client.model.plug.PlugBakerFacade;
import dragonshoard.misc.pipes.client.model.plug.PlugBakerSimple;
import dragonshoard.misc.pipes.client.render.PipeBehaviourRendererStripes;
import dragonshoard.misc.pipes.client.render.PipeFlowRendererFluids;
import dragonshoard.misc.pipes.client.render.PipeFlowRendererItems;
import dragonshoard.misc.pipes.client.render.PipeFlowRendererRf;
import dragonshoard.misc.pipes.client.render.RenderPipeHolder;
import dragonshoard.misc.pipes.core.behaviour.PipeBehaviourStripes;
import dragonshoard.misc.pipes.core.flow.PipeFlowFluids;
import dragonshoard.misc.pipes.core.flow.PipeFlowItems;
import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux;
import dragonshoard.misc.pump.render.RenderPump;
import dragonshoard.misc.tank.render.RenderTank;
import dragonshoard.misc.tank.menu.TankMenus;
import dragonshoard.misc.tank.gui.GuiTank;
import dragonshoard.misc.quarry.render.RenderQuarry;
import dragonshoard.registry.BlockEntityReg;
import dragonshoard.core.client.model.MutableQuad;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.util.RandomSource;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

@Mod.EventBusSubscriber(
        modid = DragonsHoard.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT
)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        // Tank textures contain transparent pixels. Without the cutout layer,
        // those pixels are rendered as black in the solid block pass.
        event.enqueueWork(() -> ItemBlockRenderTypes.setRenderLayer(
                BlockReg.TANK.get(),
                RenderType.cutout()
        ));
        event.enqueueWork(() -> MenuScreens.register(
                TankMenus.TANK.get(),
                GuiTank::new
        ));
    }

    @SubscribeEvent
    public static void registerRenderers(
            EntityRenderersEvent.RegisterRenderers event
    ) {
        event.registerBlockEntityRenderer(
                BlockEntityReg.PUMP.get(),
                RenderPump::new
        );
        event.registerBlockEntityRenderer(
                BlockEntityReg.TANK.get(),
                RenderTank::new
        );
        event.registerBlockEntityRenderer(
                BlockEntityReg.QUARRY.get(),
                RenderQuarry::new
        );
        event.registerBlockEntityRenderer(
                BlockEntityReg.PIPE_HOLDER.get(),
                RenderPipeHolder::new
        );

        registerPipeClientRenderers();
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                PipeBlockColours.INSTANCE,
                BlockReg.PIPE_HOLDER.get()
        );
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                FacadeItemColours.INSTANCE,
                FacadeItems.FACADE.get()
        );
    }

    private static void registerPipeClientRenderers() {
        PipeApiClient.registry = PipeRegistryClient.INSTANCE;

        PipeRegistryClient.INSTANCE.registerRenderer(
                PipeFlowFluids.class,
                PipeFlowRendererFluids.INSTANCE
        );
        PipeRegistryClient.INSTANCE.registerRenderer(
                PipeFlowItems.class,
                PipeFlowRendererItems.INSTANCE
        );
        PipeRegistryClient.INSTANCE.registerRenderer(
                PipeFlowRedstoneFlux.class,
                PipeFlowRendererRf.INSTANCE
        );
        PipeRegistryClient.INSTANCE.registerRenderer(
                PipeBehaviourStripes.class,
                PipeBehaviourRendererStripes.INSTANCE
        );

        PipeRegistryClient.INSTANCE.registerBaker(
                KeyPlugFacade.class,
                PlugBakerFacade.INSTANCE
        );

        PipeRegistryClient.INSTANCE.registerBaker(
                KeyPlugBlocker.class,
                new PlugBakerSimple<>(
                        () -> {
                            var model = Minecraft.getInstance()
                                    .getModelManager()
                                    .getModel(new ModelResourceLocation(
                                            new ResourceLocation(
                                                    DragonsHoard.MOD_ID,
                                                    "plugs/blocker"
                                            ),
                                            "standalone"
                                    ));

                            return model.getQuads(
                                            null,
                                            null,
                                            RandomSource.create()
                                    )
                                    .stream()
                                    .map(quad -> new MutableQuad()
                                            .fromBakedBlock(quad))
                                    .toArray(MutableQuad[]::new);
                        }
                )
        );
    }
}
