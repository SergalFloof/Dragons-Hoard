
package dragonshoard.arboretum.api.core;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * Get the instance from {@link ForestryAPI#textureManager}.
 */
@OnlyIn(Dist.CLIENT)
public interface ITextureManager {

    /**
     * Location of Forestry's GUI texture atlas.
     * Used to identify the atlas for GUI texture operations.
     */
    ResourceLocation getGuiTextureMap();

    /**
     * Get a texture atlas sprite registered by Forestry
     * for its GUI texture atlas.
     */
    TextureAtlasSprite getDefault(String ident);

    /**
     * Register a sprite with Forestry's GUI texture atlas.
     */
    TextureAtlasSprite registerGuiSprite(ResourceLocation location);
}
