package dragonshoard.misc.pipes.client.model;

import java.util.List;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableSet;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;

import dragonshoard.api.pipes.core.IPipeHolder;
import dragonshoard.api.pipes.pluggable.IPluggableStaticBaker;
import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;
import dragonshoard.core.client.model.IModelCache;
import dragonshoard.core.client.model.ModelCache;
import dragonshoard.misc.pipes.client.PipeRegistryClient;

public final class PipeModelCachePluggable {

    public static final IModelCache<PluggableKey> cacheCutoutAll;
    public static final IModelCache<PluggableKey> cacheTranslucentAll;

    public static final ModelCache<PluggableModelKey> cacheCutoutSingle;
    public static final ModelCache<PluggableModelKey> cacheTranslucentSingle;

    static {
        cacheCutoutSingle = new ModelCache<>(PipeModelCachePluggable::generate);
        cacheCutoutAll = new ModelCache<>(
                key -> generateAll(key, cacheCutoutSingle)
        );

        cacheTranslucentSingle = new ModelCache<>(PipeModelCachePluggable::generate);
        cacheTranslucentAll = new ModelCache<>(
                key -> generateAll(key, cacheTranslucentSingle)
        );
    }

    private PipeModelCachePluggable() {
    }

    private static <K extends PluggableModelKey> List<BakedQuad> generate(K key) {
        if (key == null) {
            return ImmutableList.of();
        }

        IPluggableStaticBaker<K> baker = PipeRegistryClient.getPlugBaker(key);
        if (baker == null) {
            return ImmutableList.of();
        }

        return baker.bake(key);
    }

    private static List<BakedQuad> generateAll(
            PluggableKey key,
            IModelCache<PluggableModelKey> singleCache
    ) {
        if (key == null || key.getKeys().isEmpty()) {
            return ImmutableList.of();
        }

        ImmutableList.Builder<BakedQuad> builder = ImmutableList.builder();

        for (PluggableModelKey pluggableKey : key.getKeys()) {
            builder.addAll(singleCache.bake(pluggableKey));
        }

        return builder.build();
    }

    public static class PluggableKey {

        private final ImmutableSet<PluggableModelKey> pluggables;
        private final int hash;

        public PluggableKey(RenderType renderType, IPipeHolder holder) {
            ImmutableSet.Builder<PluggableModelKey> builder =
                    ImmutableSet.builder();

            for (Direction side : Direction.values()) {
                PipePluggable pluggable = holder.getPluggable(side);

                if (pluggable == null) {
                    continue;
                }

                PluggableModelKey key =
                        pluggable.getModelRenderKey(renderType);

                if (key == null) {
                    continue;
                }

                builder.add(key);
            }

            this.pluggables = builder.build();
            this.hash = pluggables.hashCode();
        }

        public ImmutableSet<PluggableModelKey> getKeys() {
            return pluggables;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) {
                return true;
            }

            if (obj == null || getClass() != obj.getClass()) {
                return false;
            }

            PluggableKey other = (PluggableKey) obj;
            return pluggables.equals(other.pluggables);
        }
    }
}