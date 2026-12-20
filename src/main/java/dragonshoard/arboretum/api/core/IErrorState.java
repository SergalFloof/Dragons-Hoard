package dragonshoard.arboretum.api.core;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IErrorState {

	short getID();

	String getUniqueName();

	String getUnlocalizedDescription();

	String getUnlocalizedHelp();

	@OnlyIn(Dist.CLIENT)
	void registerSprite();

	/**
	 * Sprite registered to the Gui Texture Map at {@link ITextureManager}
	 */
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSprite();

}
