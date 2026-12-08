package dragonshoard.forestry.api.design;

import dragonshoard.forestry.api.core.ISpriteRegister;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface IPattern extends ISpriteRegister {
	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getPrimarySprite(IDesignSystem system);

	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSecondarySprite(IDesignSystem system);

	ILayout getRotation();

	ILayout getHorizontalFlip();

	int getIndex();
}
