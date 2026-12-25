
package dragonshoard.misc.pipes.client.model;

import java.util.List;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseCutoutKey;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseTranslucentKey;

public enum PipeBaseModelGenConnected implements IPipeBaseModelGen {
    INSTANCE;

    @Override
    public TextureAtlasSprite[] getItemSprites(PipeDefinition definition) {
        return PipeBaseModelGenStandard.INSTANCE.getItemSprites(definition);
    }

    @Override
    public List<BakedQuad> generateTranslucent(PipeBaseTranslucentKey key) {
        return PipeBaseModelGenStandard.INSTANCE.generateTranslucent(key);
    }

    @Override
    public List<BakedQuad> generateCutout(PipeBaseCutoutKey key) {
        return List.of();
    }
}
