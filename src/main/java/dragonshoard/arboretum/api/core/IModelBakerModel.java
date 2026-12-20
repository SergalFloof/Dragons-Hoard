package dragonshoard.arboretum.api.core;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;

/**
 * Extended baked model interface for legacy custom model transformations.
 *
 * @deprecated Legacy model-baking API. Use modern model loader and baking
 * extensions instead.
 */
@Deprecated
public interface IModelBakerModel extends BakedModel {

	void setGui3d(boolean gui3d);

	void setAmbientOcclusion(boolean ambientOcclusion);

	void setParticleSprite(TextureAtlasSprite particleSprite);

	void addQuad(@Nullable Direction facing, BakedQuad quad);

	void setRotation(float[] rotation);

	void setTranslation(float[] translation);

	void setScale(float[] scale);

	float[] getRotation();

	float[] getTranslation();

	float[] getScale();
}