package dragonshoard.registry;

import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.pluggable.PluggableDefinition;
import dragonshoard.misc.facades.plug.PluggableFacade;
import net.minecraft.resources.ResourceLocation;

public final class FacadePlugs {

    public static PluggableDefinition facade;

    private FacadePlugs() {
    }

    public static void register() {
        facade = new PluggableDefinition(
            new ResourceLocation("dragons_hoard", "facade"),
            PluggableFacade::new,
            PluggableFacade::new
        );

        PipeApi.pluggableRegistry.register(facade);
    }
}