package dragonshoard.core.gui.json;

import dragonshoard.api.core.render.ISprite;
import dragonshoard.core.client.sprite.SpriteRaw;

import net.minecraft.client.renderer.texture.TextureAtlas;

public class SpriteDelegate implements ISprite {

    public ISprite delegate;

    public SpriteDelegate(ISprite delegate) {
        this.delegate = delegate;
    }

    public SpriteDelegate() {
        this(new SpriteRaw(
                TextureAtlas.LOCATION_BLOCKS,
                0.0,
                0.0,
                1.0,
                1.0
        ));
    }

    @Override
    public void bindTexture() {
        if (this.delegate != null) {
            this.delegate.bindTexture();
        }
    }

    @Override
    public double getInterpU(double u) {
        return this.delegate == null
                ? 0.0
                : this.delegate.getInterpU(u);
    }

    @Override
    public double getInterpV(double v) {
        return this.delegate == null
                ? 0.0
                : this.delegate.getInterpV(v);
    }
}