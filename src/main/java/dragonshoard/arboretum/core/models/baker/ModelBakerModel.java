
package dragonshoard.arboretum.core.models.baker;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.tuple.Pair;

import dragonshoard.arboretum.api.core.IModelBakerModel;
import dragonshoard.arboretum.core.debug.ModelPathDiagnostics;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;

public class ModelBakerModel implements IModelBakerModel {

	private boolean isGui3d;
	private boolean isAmbientOcclusion;
	private boolean includeDirectionalQuadsInGeneral;

	private TextureAtlasSprite particleSprite;
	private ItemTransforms transforms = ItemTransforms.NO_TRANSFORMS;

	@Nullable
	private ModelState modelState;

	private final Map<Direction, List<BakedQuad>> faceQuads;
	private final List<BakedQuad> generalQuads;
	private final List<Pair<BlockState, BakedModel>> models;
	private final List<Pair<BlockState, BakedModel>> modelsPost;

	private float[] rotation = getDefaultRotation();
	private float[] translation = getDefaultTranslation();
	private float[] scale = getDefaultScale();

	public ModelBakerModel(ModelState modelState, TextureAtlasSprite particleSprite) {
		this.models = new ArrayList<>();
		this.modelsPost = new ArrayList<>();
		this.faceQuads = new EnumMap<>(Direction.class);
		this.generalQuads = new ArrayList<>();

		this.particleSprite = particleSprite;
		this.isGui3d = true;
		this.isAmbientOcclusion = false;

		setModelState(modelState);

		for (Direction face : Direction.values()) {
			faceQuads.put(face, new ArrayList<>());
		}
	}

	private ModelBakerModel(
		List<Pair<BlockState, BakedModel>> models,
		List<Pair<BlockState, BakedModel>> modelsPost,
		Map<Direction, List<BakedQuad>> faceQuads,
		List<BakedQuad> generalQuads,
		boolean isGui3d,
		boolean isAmbientOcclusion,
		@Nullable ModelState modelState,
		float[] rotation,
		float[] translation,
		float[] scale,
		TextureAtlasSprite particleSprite
	) {
		this.models = models;
		this.modelsPost = modelsPost;
		this.faceQuads = faceQuads;
		this.generalQuads = generalQuads;
		this.isGui3d = isGui3d;
		this.isAmbientOcclusion = isAmbientOcclusion;
		this.rotation = rotation;
		this.translation = translation;
		this.scale = scale;
		this.particleSprite = particleSprite;
		this.transforms = ItemTransforms.NO_TRANSFORMS;

		setModelState(modelState);
	}

	@Override
	public void setGui3d(boolean gui3d) {
		this.isGui3d = gui3d;
	}

	@Override
	public boolean isGui3d() {
		return isGui3d;
	}

	public void setItemModel(boolean itemModel) {
		this.includeDirectionalQuadsInGeneral = itemModel;
	}

	@Override
	public void setAmbientOcclusion(boolean ambientOcclusion) {
		this.isAmbientOcclusion = ambientOcclusion;
	}

	@Override
	public boolean useAmbientOcclusion() {
		return isAmbientOcclusion;
	}

	@Override
	public boolean usesBlockLight() {
		return true;
	}

	@Override
	public void setParticleSprite(TextureAtlasSprite particleSprite) {
		this.particleSprite = particleSprite;
	}

	@Override
	public TextureAtlasSprite getParticleIcon() {
		return particleSprite;
	}

	@Override
	public boolean isCustomRenderer() {
		return false;
	}

	@Override
	public ItemTransforms getTransforms() {
		return transforms;
	}

	public void setTransforms(ItemTransforms transforms) {
		this.transforms = transforms;
	}

	@Override
	public ItemOverrides getOverrides() {
		return ItemOverrides.EMPTY;
	}

	private static float[] getDefaultRotation() {
		return new float[]{-80, -45, 170};
	}

	private static float[] getDefaultTranslation() {
		return new float[]{0, 1.5F, -2.75F};
	}

	private static float[] getDefaultScale() {
		return new float[]{0.375F, 0.375F, 0.375F};
	}

	@Override
	public void setRotation(float[] rotation) {
		this.rotation = rotation;
	}

	@Override
	public void setTranslation(float[] translation) {
		this.translation = translation;
	}

	@Override
	public void setScale(float[] scale) {
		this.scale = scale;
	}

	@Override
	public float[] getRotation() {
		return rotation;
	}

	@Override
	public float[] getTranslation() {
		return translation;
	}

	@Override
	public float[] getScale() {
		return scale;
	}

	public void setModelState(@Nullable ModelState modelState) {
		this.modelState = modelState;
	}

	public void addModelQuads(Pair<BlockState, BakedModel> model) {
		this.models.add(model);
	}

	public void addModelQuadsPost(Pair<BlockState, BakedModel> model) {
		this.modelsPost.add(model);
	}

	@Override
	public void addQuad(@Nullable Direction facing, BakedQuad quad) {
		if (facing != null) {
			faceQuads.get(facing).add(quad);
		} else {
			generalQuads.add(quad);
		}
	}

	@Override
	public List<BakedQuad> getQuads(
		@Nullable BlockState state,
		@Nullable Direction side,
		RandomSource random
	) {
		List<BakedQuad> quads = new ArrayList<>();

		for (Pair<BlockState, BakedModel> model : models) {
			List<BakedQuad> modelQuads =
				model.getRight().getQuads(model.getLeft(), side, random);

			if (!modelQuads.isEmpty()) {
				quads.addAll(modelQuads);
			}
		}

		if (side != null) {
			// Directional queries must return only quads assigned to that face.
			quads.addAll(faceQuads.get(side));
		} else {
			// General quads are requested with side == null. Returning them
			// during directional queries makes the renderer process the same
			// faces repeatedly with unrelated face-lighting context.
			if (includeDirectionalQuadsInGeneral) {
				// Item rendering requests general quads with a null side. Include
				// every directional face so the custom model remains a solid 3D item.
				for (Direction face : Direction.values()) {
					quads.addAll(faceQuads.get(face));
				}
			}
			quads.addAll(generalQuads);
		}

		for (Pair<BlockState, BakedModel> model : modelsPost) {
			List<BakedQuad> modelQuads =
				model.getRight().getQuads(model.getLeft(), side, random);

			if (!modelQuads.isEmpty()) {
				quads.addAll(modelQuads);
			}
		}

        if (side == null) {
            int directionalCount = 0;
            for (Direction face : Direction.values()) {
                directionalCount += faceQuads.get(face).size();
            }
            ModelPathDiagnostics.logMessage(
                    "MODEL BAKER GETQUADS"
                    + " | SIDE: null"
                    + " | STATE: " + state
                    + " | ITEM QUADS RETURNED: " + quads.size()
                    + " | DIRECTIONAL STORED: " + directionalCount
                    + " | GENERAL STORED: " + generalQuads.size()
                    + " | INCLUDE DIRECTIONAL: " + includeDirectionalQuadsInGeneral
            );
        }
		return quads;
	}

	public ModelBakerModel copy() {
		return new ModelBakerModel(
			models,
			modelsPost,
			faceQuads,
			generalQuads,
			isGui3d,
			isAmbientOcclusion,
			modelState,
			rotation,
			translation,
			scale,
			particleSprite
		);
	}
}
