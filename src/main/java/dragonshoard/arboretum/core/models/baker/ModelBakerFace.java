
package dragonshoard.arboretum.core.models.baker;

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
	public final boolean shade;
	public final boolean general;

	public ModelBakerFace(Direction face, int colorIndex, TextureAtlasSprite sprite) {
		this(face, colorIndex, sprite, 0.0F, true, false);
	}

	public ModelBakerFace(Direction face, int colorIndex, TextureAtlasSprite sprite, float offset) {
		this(face, colorIndex, sprite, offset, true, false);
	}

	public ModelBakerFace(
			Direction face,
			int colorIndex,
			TextureAtlasSprite sprite,
			float offset,
			boolean shade) {
		this(face, colorIndex, sprite, offset, shade, false);
	}

	public ModelBakerFace(
			Direction face,
			int colorIndex,
			TextureAtlasSprite sprite,
			float offset,
			boolean shade,
			boolean general) {
		this.colorIndex = colorIndex;
		this.face = face;
		this.sprite = sprite;
		this.offset = offset;
		this.shade = shade;
		this.general = general;
	}
}
