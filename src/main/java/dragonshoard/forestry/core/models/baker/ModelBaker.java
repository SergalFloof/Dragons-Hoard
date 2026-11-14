package dragonshoard.forestry.core.models.baker;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;

import dragonshoard.forestry.api.core.IModelBaker;
import dragonshoard.forestry.api.core.IModelBakerModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.MissingTextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/**
 * A model baker to make custom block models with more than one texture layer.
 */
@OnlyIn(Dist.CLIENT)
public final class ModelBaker implements IModelBaker {

    private static final float[] UVS = new float[]{
        0.0F, 0.0F, 16.0F, 16.0F,
        0.0F, 0.0F, 16.0F, 16.0F
    };

    private static final FaceBakery FACE_BAKERY = new FaceBakery();

    private static final Vector3f POS_FROM = new Vector3f(0.0F, 0.0F, 0.0F);
    private static final Vector3f POS_TO = new Vector3f(16.0F, 16.0F, 16.0F);

    private static final ResourceLocation MODEL_LOCATION =
        new ResourceLocation("forestry", "model_baker");

    private final List<ModelBakerFace> faces = new ArrayList<>();

    // Custom farm-model element quads retain their individual geometry and UVs.
    private final List<FarmModelQuad> farmQuads = new ArrayList<>();

    private final List<Pair<BlockState, BakedModel>> bakedModels =
        new ArrayList<>();

    private final List<Pair<BlockState, BakedModel>> bakedModelsPost =
        new ArrayList<>();

    protected final ModelBakerModel currentModel = new ModelBakerModel(
    	    BlockModelRotation.X0_Y0,
    	    Minecraft.getInstance()
    	        .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
    	        .apply(MissingTextureAtlasSprite.getLocation())
    	);
    protected int colorIndex = -1;

    public ModelBaker() {
        // The custom baked model replaces the JSON model at runtime, so it
        // must carry the standard block-item display transforms itself.
        BakedModel referenceBlockModel = Minecraft.getInstance()
            .getBlockRenderer()
            .getBlockModel(net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState());
        currentModel.setTransforms(referenceBlockModel.getTransforms());
    }

    @Override
    public void setColorIndex(int colorIndex) {
        this.colorIndex = colorIndex;
    }

    @Override
    public void addModel(TextureAtlasSprite[] textures, int colorIndex) {
        setColorIndex(colorIndex);

        for (Direction facing : Direction.values()) {
            addFace(facing, textures[facing.ordinal()]);
        }
    }

    @Override
    public void addModel(TextureAtlasSprite texture, int colorIndex) {
        addModel(
            new TextureAtlasSprite[]{
                texture, texture, texture,
                texture, texture, texture
            },
            colorIndex
        );
    }

    @Override
    public void addBlockModel(
        @Nullable BlockPos pos,
        TextureAtlasSprite[] textures,
        int colorIndex
    ) {
        setColorIndex(colorIndex);

        if (pos != null) {
            Level level = Minecraft.getInstance().level;

            if (level != null) {
                BlockState state = level.getBlockState(pos);

                for (Direction facing : Direction.values()) {
                    BlockPos neighborPos = pos.relative(facing);

                    if (Block.shouldRenderFace(
                        state,
                        level,
                        pos,
                        facing,
                        neighborPos
                    )) {
                        addFace(facing, textures[facing.ordinal()]);
                    }
                }

                return;
            }
        }

        // No position or no client world: add all faces.
        for (Direction facing : Direction.values()) {
            addFace(facing, textures[facing.ordinal()]);
        }
    }

    @Override
    public void addBlockModel(
        @Nullable BlockPos pos,
        TextureAtlasSprite texture,
        int colorIndex
    ) {
        addBlockModel(
            pos,
            new TextureAtlasSprite[]{
                texture, texture, texture,
                texture, texture, texture
            },
            colorIndex
        );
    }


    /**
     * Adds the original Forestry farm model geometry with a texture set.
     *
     * The farm model is made from two horizontal slabs and two sets of
     * vertical frame faces. It is not a cube. Keeping the original element
     * coordinates and UV rectangles is important because the farm textures
     * are laid out specifically for these faces.
     *
     * @param textures one sprite for each Direction
     * @param colorIndex tint index, or -1 for no tint
     * @param offset distance to move each face outward, in model pixels
     */
    public void addFarmModel(
            TextureAtlasSprite[] textures,
            int colorIndex,
            float offset) {
        addFarmElement(
            new Vector3f(0.0F, 0.0F, 0.0F),
            new Vector3f(16.0F, 4.0F, 16.0F),
            textures,
            colorIndex,
            offset,
            new FarmModelFace(Direction.DOWN, new float[]{4, 4, 8, 8}, true),
            new FarmModelFace(Direction.UP, new float[]{0, 4, 4, 8}, false),
            new FarmModelFace(Direction.NORTH, new float[]{8, 4, 12, 5}, true),
            new FarmModelFace(Direction.SOUTH, new float[]{8, 6, 12, 7}, true),
            new FarmModelFace(Direction.WEST, new float[]{8, 7, 12, 8}, true),
            new FarmModelFace(Direction.EAST, new float[]{8, 5, 12, 6}, true)
        );

        addFarmElement(
            new Vector3f(0.0F, 12.0F, 0.0F),
            new Vector3f(16.0F, 16.0F, 16.0F),
            textures,
            colorIndex,
            offset,
            new FarmModelFace(Direction.DOWN, new float[]{4, 0, 8, 4}, false),
            new FarmModelFace(Direction.UP, new float[]{0, 0, 4, 4}, true),
            new FarmModelFace(Direction.NORTH, new float[]{8, 0, 12, 1}, true),
            new FarmModelFace(Direction.SOUTH, new float[]{8, 2, 12, 3}, true),
            new FarmModelFace(Direction.WEST, new float[]{8, 3, 12, 4}, true),
            new FarmModelFace(Direction.EAST, new float[]{8, 1, 12, 2}, true)
        );

        addFarmElement(
            new Vector3f(2.0F, 4.0F, 2.0F),
            new Vector3f(14.0F, 12.0F, 14.0F),
            textures,
            colorIndex,
            offset,
            new FarmModelFace(Direction.NORTH, new float[]{0, 13.5F, 3, 15.5F}, false),
            new FarmModelFace(Direction.SOUTH, new float[]{6, 13.5F, 9, 15.5F}, false),
            new FarmModelFace(Direction.WEST, new float[]{9, 13.5F, 12, 15.5F}, false),
            new FarmModelFace(Direction.EAST, new float[]{3, 13.5F, 6, 15.5F}, false)
        );

        addFarmElement(
            new Vector3f(4.0F, 4.0F, 4.0F),
            new Vector3f(12.0F, 12.0F, 12.0F),
            textures,
            colorIndex,
            offset,
            new FarmModelFace(Direction.NORTH, new float[]{6, 10, 8, 12}, false),
            new FarmModelFace(Direction.SOUTH, new float[]{10, 10, 12, 12}, false),
            new FarmModelFace(Direction.WEST, new float[]{12, 10, 14, 12}, false),
            new FarmModelFace(Direction.EAST, new float[]{8, 10, 10, 12}, false)
        );
    }

    private void addFarmElement(
            Vector3f from,
            Vector3f to,
            TextureAtlasSprite[] textures,
            int colorIndex,
            float offset,
            FarmModelFace... elementFaces) {
        for (FarmModelFace elementFace : elementFaces) {
            Vector3f faceFrom = new Vector3f(from);
            Vector3f faceTo = new Vector3f(to);

            switch (elementFace.direction) {
                case DOWN -> {
                    faceFrom.y -= offset;
                    faceTo.y -= offset;
                }
                case UP -> {
                    faceFrom.y += offset;
                    faceTo.y += offset;
                }
                case NORTH -> {
                    faceFrom.z -= offset;
                    faceTo.z -= offset;
                }
                case SOUTH -> {
                    faceFrom.z += offset;
                    faceTo.z += offset;
                }
                case WEST -> {
                    faceFrom.x -= offset;
                    faceTo.x -= offset;
                }
                case EAST -> {
                    faceFrom.x += offset;
                    faceTo.x += offset;
                }
            }

            BlockElementFace face = new BlockElementFace(
                elementFace.cullFace ? elementFace.direction : null,
                colorIndex,
                "",
                new BlockFaceUV(elementFace.uv, 0)
            );

            BakedQuad quad = FACE_BAKERY.bakeQuad(
                faceFrom,
                faceTo,
                face,
                textures[elementFace.direction.ordinal()],
                elementFace.direction,
                BlockModelRotation.X0_Y0,
                null,
                true,
                MODEL_LOCATION
            );

            farmQuads.add(new FarmModelQuad(
                elementFace.direction,
                elementFace.cullFace,
                quad
            ));
        }
    }

    private static final class FarmModelFace {
        private final Direction direction;
        private final float[] uv;
        private final boolean cullFace;

        private FarmModelFace(
                Direction direction,
                float[] uv,
                boolean cullFace) {
            this.direction = direction;
            this.uv = uv;
            this.cullFace = cullFace;
        }
    }

    private static final class FarmModelQuad {
        private final Direction direction;
        private final boolean cullFace;
        private final BakedQuad quad;

        private FarmModelQuad(
                Direction direction,
                boolean cullFace,
                BakedQuad quad) {
            this.direction = direction;
            this.cullFace = cullFace;
            this.quad = quad;
        }
    }

    @Override
    public void addBakedModel(
        @Nullable BlockState state,
        BakedModel model
    ) {
        this.bakedModels.add(Pair.of(state, model));
    }

    @Override
    public void addBakedModelPost(
        @Nullable BlockState state,
        BakedModel model
    ) {
        this.bakedModelsPost.add(Pair.of(state, model));
    }

    @Override
    public void addFace(Direction facing, TextureAtlasSprite sprite) {
        TextureAtlasSprite missingSprite = Minecraft.getInstance()
            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(MissingTextureAtlasSprite.getLocation());

        if (sprite != missingSprite) {
            faces.add(new ModelBakerFace(facing, colorIndex, sprite));
        }
    }

    @Override
    public IModelBakerModel bakeModel(boolean flip) {
        // Item models are queried with side == null, unlike block models.
        currentModel.setItemModel(flip);

        BlockModelRotation modelRotation = flip
            ? BlockModelRotation.X0_Y180
            : BlockModelRotation.X0_Y0;

        // Add baked models before the generated faces.
        for (Pair<BlockState, BakedModel> bakedModel : bakedModels) {
            currentModel.addModelQuads(bakedModel);
        }

        // Add the generated faces.
        for (ModelBakerFace face : faces) {
            Direction facing = face.face;

            BlockFaceUV uvFace = new BlockFaceUV(UVS, 0);

            BlockElementFace partFace = new BlockElementFace(
                facing,
                face.colorIndex,
                "",
                uvFace
            );

            BakedQuad quad = FACE_BAKERY.bakeQuad(
                POS_FROM,
                POS_TO,
                partFace,
                face.sprite,
                facing,
                modelRotation,
                null,
                true,
                MODEL_LOCATION
            );

            // Block models keep face-cull directions. Inventory models must
            // expose every cube face as a general quad because item rendering
            // requests only side == null. Storing these faces as directional
            // quads can leave the inventory model with no usable cube geometry.
            currentModel.addQuad(flip ? null : facing, quad);
        }

        // Farm element quads follow their insertion order: base material first,
        // then the slightly offset transparent frame overlay. Item models need
        // every face in the general-quad list because they are queried with side == null.
        for (FarmModelQuad farmQuad : farmQuads) {
            currentModel.addQuad(
                flip || !farmQuad.cullFace ? null : farmQuad.direction,
                farmQuad.quad
            );
        }

        // Add post-models after the generated faces.
        for (Pair<BlockState, BakedModel> bakedModel : bakedModelsPost) {
            currentModel.addModelQuadsPost(bakedModel);
        }

        return currentModel;
    }

    @Override
    public void setModelState(@Nullable ModelState modelState) {
        currentModel.setModelState(modelState);
    }

    @Override
    public void setParticleSprite(TextureAtlasSprite particleSprite) {
        currentModel.setParticleSprite(particleSprite);
    }
}
