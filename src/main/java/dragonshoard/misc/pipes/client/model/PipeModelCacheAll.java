
package dragonshoard.misc.pipes.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;

import dragonshoard.api.pipes.core.IPipe;
import dragonshoard.api.pipes.core.PipeFaceTex;
import dragonshoard.api.pipes.pluggable.PluggableModelKey;
import dragonshoard.core.client.model.IModelCache;
import dragonshoard.core.client.model.ModelCache;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseCutoutKey;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseTranslucentKey;
import dragonshoard.misc.pipes.client.model.key.PipeModelKey;
import dragonshoard.misc.pipes.core.Pipe;
import dragonshoard.misc.pipes.tile.TilePipeHolder;

public final class PipeModelCacheAll {

    static final IModelCache<PipeAllCutoutKey> cacheCutout;
    static final IModelCache<PipeAllTranslucentKey> cacheTranslucent;

    static {
        cacheCutout = new ModelCache<>(PipeModelCacheAll::generateCutout);
        cacheTranslucent = new ModelCache<>(PipeModelCacheAll::generateTranslucent);
    }

    private PipeModelCacheAll() {
    }

    private static List<BakedQuad> generateCutout(PipeAllCutoutKey key) {
        List<BakedQuad> quads = new ArrayList<>();

        quads.addAll(PipeModelCacheBase.cacheCutout.bake(key.cutout));
        quads.addAll(PipeModelCachePluggable.cacheCutoutAll.bake(key.pluggable));

        return quads;
    }

    private static List<BakedQuad> generateTranslucent(
            PipeAllTranslucentKey key
    ) {
        List<BakedQuad> quads = new ArrayList<>();

        if (key.translucent.shouldRender()) {
            quads.addAll(
                    PipeModelCacheBase.cacheTranslucent.bake(key.translucent)
            );
        }

        quads.addAll(
                PipeModelCachePluggable.cacheTranslucentAll.bake(key.pluggable)
        );

        return quads;
    }

    public static List<BakedQuad> getCutoutModel(TilePipeHolder tile) {
        List<BakedQuad> quads = cacheCutout.bake(new PipeAllCutoutKey(tile));
        PipeModelPipelineLog.logOnce(
                "block-cutout-cache:" + tile.getBlockPos(),
                "BLOCK_CUTOUT_CACHE_OUTPUT",
                "position=" + tile.getBlockPos()
                        + "; pipe=" + tile.getPipe().getClass().getName()
                        + "; quadCount=" + quads.size());
        return quads;
    }

    public static List<BakedQuad> getTranslucentModel(TilePipeHolder tile) {
        List<BakedQuad> quads = cacheTranslucent.bake(new PipeAllTranslucentKey(tile));
        PipeModelPipelineLog.logOnce(
                "block-translucent-cache:" + tile.getBlockPos(),
                "BLOCK_TRANSLUCENT_CACHE_OUTPUT",
                "position=" + tile.getBlockPos()
                        + "; pipe=" + tile.getPipe().getClass().getName()
                        + "; quadCount=" + quads.size());
        return quads;
    }

    public static void clearModels() {
        cacheCutout.clear();
        cacheTranslucent.clear();
        PipeModelCachePluggable.cacheCutoutAll.clear();
        PipeModelCachePluggable.cacheTranslucentAll.clear();
        PipeModelCacheBase.cacheCutout.clear();
        PipeModelCacheBase.cacheTranslucent.clear();
        PipeModelCachePluggable.cacheCutoutSingle.clear();
        PipeModelCachePluggable.cacheTranslucentSingle.clear();
    }

    private static PipeModelKey getPipeModelKey(TilePipeHolder tile) {
        IPipe pipe = tile.getPipe();

        if (!(pipe instanceof Pipe actualPipe)) {
            PipeModelPipelineLog.logOnce(
                    "block-key-fallback:" + tile.getBlockPos(),
                    "BLOCK_MODEL_KEY_FALLBACK",
                    "position=" + tile.getBlockPos()
                            + "; pipeClass=" + (pipe == null ? "null" : pipe.getClass().getName())
                            + "; using DEFAULT_KEY");
            return PipeModelKey.DEFAULT_KEY;
        }

        PipeFaceTex[] sides = new PipeFaceTex[Direction.values().length];
        float[] connections = new float[Direction.values().length];

        for (Direction direction : Direction.values()) {
            int index = direction.ordinal();

            sides[index] = actualPipe.getBehaviour().getTextureData(direction);
            connections[index] = actualPipe.getConnectedDist(direction);
        }

        PipeFaceTex center = actualPipe.getBehaviour().getTextureData(null);

        PipeModelPipelineLog.logOnce(
                "block-key:" + tile.getBlockPos(),
                "BLOCK_MODEL_KEY_INPUT",
                "position=" + tile.getBlockPos()
                        + "; definition=" + actualPipe.getDefinition().identifier
                        + "; center=" + PipeModelPipelineLog.describe(center)
                        + "; sides=" + describeFaces(sides)
                        + "; connections=" + java.util.Arrays.toString(connections)
                        + "; colour=" + actualPipe.getColour()
                        + "; colourType=" + actualPipe.getDefinition().getColourType());

        return new PipeModelKey(
                actualPipe.getDefinition(),
                center,
                sides,
                connections,
                actualPipe.getColour()
        );
    }

    private static String describeFaces(PipeFaceTex[] faces) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < faces.length; i++) {
            if (i > 0) result.append(", ");
            result.append(Direction.values()[i]).append('=')
                    .append(PipeModelPipelineLog.describe(faces[i]));
        }
        return result.append(']').toString();
    }

    public static final class PipeAllCutoutKey {
        private final PipeBaseCutoutKey cutout;
        private final PipeModelCachePluggable.PluggableKey pluggable;
        private final int hash;

        public PipeAllCutoutKey(TilePipeHolder tile) {
            cutout = new PipeBaseCutoutKey(getPipeModelKey(tile));
            pluggable = new PipeModelCachePluggable.PluggableKey(
                    RenderType.cutout(),
                    tile
            );
            hash = Objects.hash(cutout, pluggable);
        }

        public PipeBaseCutoutKey getBaseCutout() {
            return cutout;
        }

        public PipeModelCachePluggable.PluggableKey getPluggable() {
            return pluggable;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof PipeAllCutoutKey other)) return false;

            return cutout.equals(other.cutout)
                    && pluggable.equals(other.pluggable);
        }

        @Override
        public String toString() {
            return "PipeAllCutoutKey [base=" + cutout
                    + ", pluggable=" + pluggable + "]";
        }
    }

    public static final class PipeAllTranslucentKey {
        private final PipeBaseTranslucentKey translucent;
        private final PipeModelCachePluggable.PluggableKey pluggable;
        private final int hash;

        public PipeAllTranslucentKey(TilePipeHolder tile) {
            translucent = new PipeBaseTranslucentKey(getPipeModelKey(tile));
            pluggable = new PipeModelCachePluggable.PluggableKey(
                    RenderType.translucent(),
                    tile
            );
            hash = Objects.hash(translucent, pluggable);
        }

        public PipeBaseTranslucentKey getBaseTranslucent() {
            return translucent;
        }

        public PipeModelCachePluggable.PluggableKey getPluggable() {
            return pluggable;
        }

        @Override
        public int hashCode() {
            return hash;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof PipeAllTranslucentKey other)) return false;

            return translucent.equals(other.translucent)
                    && pluggable.equals(other.pluggable);
        }

        @Override
        public String toString() {
            return "PipeAllTranslucentKey [base=" + translucent
                    + ", pluggable=" + pluggable + "]";
        }
    }
}
