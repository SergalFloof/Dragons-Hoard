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
        if (side != null) {
            return ImmutableList.of();
        }

        TilePipeHolder tile = modelData.get(TilePipeHolder.MODEL_DATA);

        boolean translucent = renderType == RenderType.translucent();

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

            PipeModelPipelineLog.logOnce(
                    "block-model-empty:" + renderType,
                    "BLOCK_MODEL_REQUEST",
                    "tileOrPipeMissing=true; renderType=" + renderType
                            + "; translucent=" + translucent
                            + "; returnedQuadCount=" + quads.size());
            return quads;
        }

        if (translucent) {
            quads = PipeModelCacheAll.getTranslucentModel(tile);
        } else {
            quads = PipeModelCacheAll.getCutoutModel(tile);
        }

        PipeModelPipelineLog.logOnce(
                "block-model:" + tile.getBlockPos() + ":" + renderType,
                "BLOCK_MODEL_REQUEST",
                "position=" + tile.getBlockPos()
                        + "; pipeClass=" + tile.getPipe().getClass().getName()
                        + "; renderType=" + renderType
                        + "; translucent=" + translucent
                        + "; returnedQuadCount=" + quads.size());
        return quads;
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