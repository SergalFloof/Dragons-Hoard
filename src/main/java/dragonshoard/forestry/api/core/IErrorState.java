package dragonshoard.forestry.api.core;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IErrorState {

	short getID();

	String getUniqueName();

	String getUnlocalizedDescription();

	String getUnlocalizedHelp();

	@SideOnly(Side.CLIENT)
	void registerSprite();

	/**
	 * Sprite registered to the Gui Texture Map at {@link ITextureManager}
	 */
	@SideOnly(Side.CLIENT)
	TextureAtlasSprite getSprite();

}
