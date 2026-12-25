package dragonshoard.misc.pipes.client.model;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.core.config.DetailedConfigOption;

import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseCutoutKey;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseTranslucentKey;

public interface IPipeBaseModelGen {

    DetailedConfigOption OPTION_INSIDE_COLOUR_MULT =
            new DetailedConfigOption("render.pipe.misc.inside.shade", "0.725");

    List<BakedQuad> generateCutout(PipeBaseCutoutKey key);

    List<BakedQuad> generateTranslucent(PipeBaseTranslucentKey key);

    TextureAtlasSprite[] getItemSprites(PipeDefinition definition);
}