package dragonshoard.forestry.api.core.gui;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IForestrySprite {
	@SideOnly(Side.CLIENT)
	TextureAtlasSprite getSprite();
}
