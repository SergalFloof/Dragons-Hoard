
package dragonshoard.misc.pipes.core;

import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeFlowType;
import dragonshoard.misc.pipes.core.flow.PipeFlowFluids;
import dragonshoard.misc.pipes.core.flow.PipeFlowItems;
import dragonshoard.misc.pipes.core.flow.PipeFlowRedstoneFlux;
import dragonshoard.misc.pipes.core.flow.PipeFlowStructure;
import dragonshoard.misc.pipes.stripes.PipeExtensionManager;
import dragonshoard.misc.pipes.stripes.StripesHandlerPipes;
import dragonshoard.registry.PipePluggableRegistry;
import net.minecraftforge.common.MinecraftForge;

public final class PipeSystem {

    private static boolean initialized;

    private PipeSystem() {
    }

    public static void initialize() {
        if (initialized) {
            return;
        }

        // Core registries
        PipeApi.pipeRegistry = PipeRegistry.INSTANCE;
        PipeApi.pluggableRegistry = PipePluggableRegistry.INSTANCE;
        PipeApi.stripeRegistry = StripesRegistry.INSTANCE;
        PipeApi.extensionManager = PipeExtensionManager.INSTANCE;

        // Pipe flow types
        PipeApi.flowStructure = new PipeFlowType(
                PipeFlowStructure::new,
                PipeFlowStructure::new
        );

        PipeApi.flowItems = new PipeFlowType(
                PipeFlowItems::new,
                PipeFlowItems::new
        );

        PipeApi.flowFluids = new PipeFlowType(
                PipeFlowFluids::new,
                PipeFlowFluids::new
        );

        PipeApi.flowRf = new PipeFlowType(
                PipeFlowRedstoneFlux::new,
                PipeFlowRedstoneFlux::new
        );

        // Stripes handlers
        StripesRegistry.INSTANCE.addHandler(
                new StripesHandlerPipes()
        );

        // Process queued pipe extensions at the end of server ticks.
        MinecraftForge.EVENT_BUS.register(
                PipeExtensionManager.INSTANCE
        );

        // Register the BuildCraft pipe definitions.
        BCTransportPipes.preInit();

        initialized = true;
    }
}
