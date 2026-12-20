
package dragonshoard.arboretum.core.render;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.gui.IForestrySprite;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ForestrySprite extends ForestryResource implements IForestrySprite {

    @Nullable
    private TextureAtlasSprite sprite;

    public ForestrySprite(String modId, ResourceType type, String path) {
        super(modId, type, path);
        ForestryResourceManager.getInstance().registerSprite(this);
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

