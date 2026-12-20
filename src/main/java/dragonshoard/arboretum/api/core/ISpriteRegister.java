package dragonshoard.arboretum.api.core;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ISpriteRegister {

	@OnlyIn(Dist.CLIENT)
	void registerSprites(ITextureManager manager);

}
