package dragonshoard.misc.pipes.client;

import java.util.HashMap;
import java.util.Map;

import dragonshoard.api.pipes.core.IPipeBehaviourRenderer;
import dragonshoard.api.pipes.core.IPipeFlowRenderer;
import dragonshoard.api.pipes.core.PipeApiClient.IClientRegistry;
import dragonshoard.api.pipes.core.PipeBehaviour;
import dragonshoard.api.pipes.core.PipeFlow;
import dragonshoard.api.pipes.pluggable.IPlugDynamicRenderer;
import dragonshoard.api.pipes.pluggable.IPluggableStaticBaker;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;

public enum PipeRegistryClient implements IClientRegistry {
    INSTANCE;

    private final Map<Class<?>, IPipeFlowRenderer<?>> flowRenderMap =
            new HashMap<>();

    private final Map<Class<?>, IPipeBehaviourRenderer<?>> behaviourRenderMap =
            new HashMap<>();

    private final Map<Class<?>, IPlugDynamicRenderer<?>> plugRenderMap =
            new HashMap<>();

    private final Map<Class<?>, IPluggableStaticBaker<?>> plugBakerMap =
            new HashMap<>();

    @Override
    public <F extends PipeFlow> void registerRenderer(
            Class<? extends F> flowClass,
            IPipeFlowRenderer<F> renderer
    ) {
        flowRenderMap.put(flowClass, renderer);
    }

    @Override
    public <B extends PipeBehaviour> void registerRenderer(
            Class<? extends B> behaviourClass,
            IPipeBehaviourRenderer<B> renderer
    ) {
        behaviourRenderMap.put(behaviourClass, renderer);
    }

    @Override
    public <P extends PipePluggable> void registerRenderer(
            Class<? extends P> plugClass,
            IPlugDynamicRenderer<P> renderer
    ) {
        plugRenderMap.put(plugClass, renderer);
    }

    @Override
    public <P extends PluggableModelKey> void registerBaker(
            Class<? extends P> keyClass,
            IPluggableStaticBaker<P> baker
    ) {
        plugBakerMap.put(keyClass, baker);
    }

    @SuppressWarnings("unchecked")
    public static <F extends PipeFlow> IPipeFlowRenderer<F> getFlowRenderer(
            F flow
    ) {
        return (IPipeFlowRenderer<F>)
                INSTANCE.flowRenderMap.get(flow.getClass());
    }

    @SuppressWarnings("unchecked")
    public static <B extends PipeBehaviour> IPipeBehaviourRenderer<B>
    getBehaviourRenderer(B behaviour) {
        return (IPipeBehaviourRenderer<B>)
                INSTANCE.behaviourRenderMap.get(behaviour.getClass());
    }

    @SuppressWarnings("unchecked")
    public static <P extends PipePluggable> IPlugDynamicRenderer<P>
    getPlugRenderer(P plug) {
        return (IPlugDynamicRenderer<P>)
                INSTANCE.plugRenderMap.get(plug.getClass());
    }

    @SuppressWarnings("unchecked")
    public static <P extends PluggableModelKey> IPluggableStaticBaker<P>
    getPlugBaker(P key) {
        return (IPluggableStaticBaker<P>)
                INSTANCE.plugBakerMap.get(key.getClass());
    }
}