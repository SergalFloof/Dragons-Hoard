package dragonshoard.forestry.api.core;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface ISpriteRegister {

	@SideOnly(Side.CLIENT)
	void registerSprites(ITextureManager manager);

}
