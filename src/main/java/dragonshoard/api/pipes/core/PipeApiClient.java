package dragonshoard.api.pipes.core;

import dragonshoard.api.pipes.pluggable.IPlugDynamicRenderer;
import dragonshoard.api.pipes.pluggable.IPluggableStaticBaker;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public enum PipeApiClient {
    INSTANCE;

    public static IClientRegistry registry;

    public interface IClientRegistry {

        <F extends PipeFlow> void registerRenderer(
                Class<? extends F> flowClass,
                IPipeFlowRenderer<F> renderer
        );

        <B extends PipeBehaviour> void registerRenderer(
                Class<? extends B> behaviourClass,
                IPipeBehaviourRenderer<B> renderer
        );

        <P extends PipePluggable>
        void registerRenderer(
                Class<? extends P> pluggableClass,
                IPlugDynamicRenderer<P> renderer
        );

        <P extends PluggableModelKey> void registerBaker(
                Class<? extends P> modelKeyClass,
                IPluggableStaticBaker<P> baker
        );
    }
}