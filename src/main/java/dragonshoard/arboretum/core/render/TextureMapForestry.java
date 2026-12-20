
package dragonshoard.arboretum.core.render;

import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Provides access to Arboretum's GUI texture atlas.
 *
 * Sprite registration and atlas stitching are handled by Forge's
 * modern texture atlas lifecycle.
 */
@OnlyIn(Dist.CLIENT)
public class TextureMapForestry {

    private final ResourceLocation atlasLocation;

    public TextureMapForestry(String basePath) {
        this.atlasLocation = new ResourceLocation(
                "arboretum",
                "textures/atlas/" + basePath + ".png"
        );
    }

    public ResourceLocation getAtlasLocation() {
        return atlasLocation;
    }

    /**
     * Returns the sprite registered in Arboretum's GUI atlas.
     *
     * The atlas itself is managed by Minecraft, so sprite lookup
     * should be performed through the registered atlas instance.
     */
    public TextureAtlas getAtlas() {
        return null;
    }

    /**
     * Returns a sprite location within Arboretum's GUI atlas.
     */
    public ResourceLocation getSpriteLocation(ResourceLocation location) {
        return location;
    }
}
