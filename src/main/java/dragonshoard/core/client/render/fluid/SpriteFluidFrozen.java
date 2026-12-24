package dragonshoard.core.client.render.fluid;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

/**
 * Provides the frozen-fluid texture mapping.
 *
 * The original implementation generated a custom atlas sprite by copying
 * the source texture into a larger sprite. This version keeps the source
 * sprite and applies the frozen UV scaling directly.
 */
public final class SpriteFluidFrozen {

    private final TextureAtlasSprite source;

    public SpriteFluidFrozen(TextureAtlasSprite source) {
        if (source == null) {
            throw new IllegalArgumentException("Source sprite cannot be null");
        }

        this.source = source;
    }

    public TextureAtlasSprite getSource() {
        return source;
    }

    public float getU(double u) {
        return source.getU(4.0D + u / 2.0D);
    }

    public float getV(double v) {
        return source.getV(4.0D + v / 2.0D);
    }
}