package dragonshoard.misc.pipes.client.model;

import java.util.List;

import com.google.common.collect.ImmutableList;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.ChunkRenderTypeSet;
import dragonshoard.misc.pipes.client.PipeRenderDebug;
import dragonshoard.misc.pipes.client.PipeSprites;
import dragonshoard.misc.pipes.client.model.key.PipeModelKey;
import dragonshoard.misc.pipes.tile.TilePipeHolder;

public enum ModelPipe implements BakedModel {
    INSTANCE;

    @Override
    public List<BakedQuad> getQuads(
            BlockState state,
            Direction side,
            RandomSource random
    ) {
        return getQuads(
                state,
                side,
                random,
                ModelData.EMPTY,
                null
        );
    }

    @Override
    public List<BakedQuad> getQuads(
            BlockState state,
            Direction side,
            RandomSource random,
            ModelData modelData,
            RenderType renderType
    ) {
        TilePipeHolder tile = modelData.get(TilePipeHolder.MODEL_DATA);

        boolean logCall = PipeRenderDebug.shouldLogModelCall();
        if (logCall) {
            PipeRenderDebug.log(
                    "GET_QUADS side=" + side
                            + ", renderType=" + renderType
                            + ", state=" + state
                            + ", tile=" + (tile == null ? "<null>" : tile.getClass().getSimpleName())
                            + ", pipe=" + (tile == null || tile.getPipe() == null
                                    ? "<null>" : tile.getPipe().getClass().getSimpleName())
            );
        }

        if (side != null) {
            return ImmutableList.of();
        }

        boolean translucent = renderType == RenderType.translucent();
        boolean allLayers = renderType == null;

        List<BakedQuad> quads;

        if (tile == null || tile.getPipe() == null) {
            if (translucent) {
                quads = ImmutableList.of();
            } else {
                quads = PipeModelCacheBase.cacheCutout.bake(
                        new PipeModelCacheBase.PipeBaseCutoutKey(
                                PipeModelKey.DEFAULT_KEY
                        )
                );
            }

            if (logCall) {
                PipeRenderDebug.log(
                        "GET_QUADS_RESULT defaultPipeModel translucent=" + translucent
                                + ", quads=" + quads.size()
                );
            }
            return quads;
        }

        if (translucent) {
            quads = PipeModelCacheAll.getTranslucentModel(tile);
        } else if (allLayers) {
            quads = ImmutableList.<BakedQuad>builder()
                    .addAll(PipeModelCacheAll.getCutoutModel(tile))
                    .addAll(PipeModelCacheAll.getTranslucentModel(tile))
                    .build();
        } else {
            quads = PipeModelCacheAll.getCutoutModel(tile);
        }

        if (logCall) {
            PipeRenderDebug.log(
                    "GET_QUADS_RESULT tilePipe translucent=" + translucent
                            + ", quads=" + quads.size()
            );
        }
        return quads;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(
            BlockState state,
            RandomSource random,
            ModelData modelData
    ) {
        // Pipe textures contain transparent pixels, and coloured pipes also
        // render a separate translucent overlay. Solid rendering turns the
        // transparent texture areas black.
        return ChunkRenderTypeSet.of(
                RenderType.cutout(),
                RenderType.translucent()
        );
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean usesBlockLight() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public net.minecraft.client.renderer.texture.TextureAtlasSprite getParticleIcon() {
        return PipeSprites.PIPE_PARTICLE.getSprite();
    }

    @Override
    public net.minecraft.client.renderer.block.model.ItemOverrides getOverrides() {
        return net.minecraft.client.renderer.block.model.ItemOverrides.EMPTY;
    }

    @Override
    public net.minecraft.client.renderer.block.model.ItemTransforms getTransforms() {
        return net.minecraft.client.renderer.block.model.ItemTransforms.NO_TRANSFORMS;
    }
}