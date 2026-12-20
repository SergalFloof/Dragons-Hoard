package dragonshoard.arboretum.api.core;

import javax.annotation.Nullable;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

/**
 * A model baker for creating custom models.
 *
 * @deprecated Legacy model-baking API. Modern model loading and baking
 * should use Minecraft's model loader and Forge model extensions.
 */
@Deprecated
public interface IModelBaker {

	void setColorIndex(int color);

	void addBlockModel(@Nullable BlockPos pos, TextureAtlasSprite[] sprites, int colorIndex);

	void addBlockModel(@Nullable BlockPos pos, TextureAtlasSprite sprite, int colorIndex);

	void addModel(TextureAtlasSprite[] textures, int colorIndex);

	void addModel(TextureAtlasSprite texture, int colorIndex);

	void addBakedModel(@Nullable BlockState state, BakedModel model);

	void addBakedModelPost(@Nullable BlockState state, BakedModel model);

	void addFace(Direction facing, TextureAtlasSprite sprite);

	void setModelState(@Nullable ModelState modelState);

	void setParticleSprite(TextureAtlasSprite particleSprite);

	IModelBakerModel bakeModel(boolean flip);
}