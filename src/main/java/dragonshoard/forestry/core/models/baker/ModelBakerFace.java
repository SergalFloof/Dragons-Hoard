
package dragonshoard.forestry.core.models.baker;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A face of a {@link ModelBakerModel}.
 */
@OnlyIn(Dist.CLIENT)
public class ModelBakerFace {

	public final Direction face;
	public final TextureAtlasSprite sprite;
	public final int colorIndex;
	public final float offset;

	public ModelBakerFace(Direction face, int colorIndex, TextureAtlasSprite sprite) {
		this(face, colorIndex, sprite, 0.0F);
	}

	public ModelBakerFace(Direction face, int colorIndex, TextureAtlasSprite sprite, float offset) {
		this.colorIndex = colorIndex;
		this.face = face;
		this.sprite = sprite;
		this.offset = offset;
	}
}
