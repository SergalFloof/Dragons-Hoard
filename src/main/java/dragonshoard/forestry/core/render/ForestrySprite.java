
package dragonshoard.forestry.core.render;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.gui.IBinnieSprite;

public class ForestrySprite extends ForestryResource implements IBinnieSprite {

    @Nullable
    private TextureAtlasSprite sprite;

    public ForestrySprite(String modId, ResourceType type, String path) {
        super(modId, type, path);
        TextureManagerForestry.getInstance().registerSpriteResource(this);
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public TextureAtlasSprite getSprite() {
        Preconditions.checkState(
                sprite != null,
                "Tried to get sprite before it is registered."
        );

        return sprite;
    }

    @OnlyIn(Dist.CLIENT)
    void setSprite(TextureAtlasSprite sprite) {
        this.sprite = sprite;
    }
}

