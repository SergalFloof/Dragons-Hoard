package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.core.ITextureManager;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * @deprecated Used for a remove feature can be remove with the next breaking version "1.13".
 */
@Deprecated
public interface IWoodProvider {
	@OnlyIn(Dist.CLIENT)
	void registerSprites(Item item, ITextureManager manager);

	/**
	 * @return The texture sprite of the wood.
	 */
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSprite(boolean isTop);

	/**
	 * @return A stack of wood from the tree to craft wood pile's or other things.
	 */
	ItemStack getWoodStack();
}
