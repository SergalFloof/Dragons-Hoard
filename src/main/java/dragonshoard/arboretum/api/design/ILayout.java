package dragonshoard.arboretum.api.design;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public interface ILayout {
	IPattern getPattern();

	boolean isInverted();

	ILayout rotateRight();

	ILayout rotateLeft();

	ILayout flipHorizontal();

	ILayout flipVertical();

	ILayout invert();

	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getPrimarySprite(IDesignSystem system);

	@OnlyIn(Dist.CLIENT)
	TextureAtlasSprite getSecondarySprite(IDesignSystem system);
}
