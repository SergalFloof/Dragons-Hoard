package dragonshoard.forestry.core.models.baker;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;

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

import dragonshoard.forestry.api.core.IModelBaker;
import dragonshoard.forestry.api.core.IModelBakerModel;
import dragonshoard.forestry.core.models.ModelManager;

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

    /**
     * Adds full-cube faces as general quads rather than direction-bucketed
     * quads. Diagnostic only: this bypasses directional face lookup/culling.
     */
    public void addBlockModelGeneral(
        TextureAtlasSprite[] textures,
        int colorIndex
    ) {
        setColorIndex(colorIndex);

        for (Direction facing : Direction.values()) {
            TextureAtlasSprite sprite = textures[facing.ordinal()];
            TextureAtlasSprite missingSprite = Minecraft.getInstance()
                .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                .apply(MissingTextureAtlasSprite.getLocation());

            if (sprite != missingSprite) {
                faces.add(new ModelBakerFace(
                    facing, colorIndex, sprite, 0.0F, false, true
                ));
            }
        }
    }

    /**
     * Adds the farm's base material faces without FaceBakery shading.
     * This is a temporary diagnostic path; normal model faces and overlay
     * layers retain their existing shading behavior.
     */
    public void addBlockModelUnshaded(
        TextureAtlasSprite[] textures,
        int colorIndex
    ) {
        setColorIndex(colorIndex);

        for (Direction facing : Direction.values()) {
            addFace(facing, textures[facing.ordinal()], 0.0F, false);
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
     * Adds Forestry's farm-frame overlay using the original farm_parent
     * element geometry. These are intentionally not full-cube faces: the
     * frame leaves the selected farm material visible between its rails.
     *
     * Faces marked as cull faces are stored directionally. Interior faces
     * remain general quads, matching the culling rules in farm_parent.json.
     */
    public void addFarmOverlay(TextureAtlasSprite[] textures, int colorIndex) {
        addFarmOverlayElement(
            new Vector3f(0.0F, 0.0F, 0.0F),
            new Vector3f(16.0F, 4.0F, 16.0F),
            colorIndex,
            new FarmOverlayFace(Direction.DOWN, new float[]{4, 4, 8, 8}, true, textures),
            new FarmOverlayFace(Direction.UP, new float[]{0, 4, 4, 8}, false, textures),
            new FarmOverlayFace(Direction.NORTH, new float[]{8, 4, 12, 5}, true, textures),
            new FarmOverlayFace(Direction.SOUTH, new float[]{8, 6, 12, 7}, true, textures),
            new FarmOverlayFace(Direction.WEST, new float[]{8, 7, 12, 8}, true, textures),
            new FarmOverlayFace(Direction.EAST, new float[]{8, 5, 12, 6}, true, textures)
        );

        addFarmOverlayElement(
            new Vector3f(0.0F, 12.0F, 0.0F),
            new Vector3f(16.0F, 16.0F, 16.0F),
            colorIndex,
            new FarmOverlayFace(Direction.DOWN, new float[]{4, 0, 8, 4}, false, textures),
            new FarmOverlayFace(Direction.UP, new float[]{0, 0, 4, 4}, true, textures),
            new FarmOverlayFace(Direction.NORTH, new float[]{8, 0, 12, 1}, true, textures),
            new FarmOverlayFace(Direction.SOUTH, new float[]{8, 2, 12, 3}, true, textures),
            new FarmOverlayFace(Direction.WEST, new float[]{8, 3, 12, 4}, true, textures),
            new FarmOverlayFace(Direction.EAST, new float[]{8, 1, 12, 2}, true, textures)
        );

        // The base material is a full cube. The original farm_parent model's
        // terrarium and showcase faces sit inside that cube (at 2..14 and
        // 4..12), so they are hidden by the base material. Keep their original
        // UV regions, but place the overlay faces on the corresponding outer
        // block planes. Store them directionally so they are emitted once for
        // the matching face instead of being repeated as general quads.
        addFarmOverlayFace(
            new Vector3f(2.0F, 4.0F, 0.0F),
            new Vector3f(14.0F, 12.0F, 0.0F),
            new FarmOverlayFace(Direction.NORTH, new float[]{0, 13.5F, 3, 15.5F}, true, textures),
            colorIndex
        );
        addFarmOverlayFace(
            new Vector3f(2.0F, 4.0F, 16.0F),
            new Vector3f(14.0F, 12.0F, 16.0F),
            new FarmOverlayFace(Direction.SOUTH, new float[]{6, 13.5F, 9, 15.5F}, true, textures),
            colorIndex
        );
        addFarmOverlayFace(
            new Vector3f(0.0F, 4.0F, 2.0F),
            new Vector3f(0.0F, 12.0F, 14.0F),
            new FarmOverlayFace(Direction.WEST, new float[]{9, 13.5F, 12, 15.5F}, true, textures),
            colorIndex
        );
        addFarmOverlayFace(
            new Vector3f(16.0F, 4.0F, 2.0F),
            new Vector3f(16.0F, 12.0F, 14.0F),
            new FarmOverlayFace(Direction.EAST, new float[]{3, 13.5F, 6, 15.5F}, true, textures),
            colorIndex
        );

        addFarmOverlayFace(
            new Vector3f(4.0F, 4.0F, 0.0F),
            new Vector3f(12.0F, 12.0F, 0.0F),
            new FarmOverlayFace(Direction.NORTH, new float[]{6, 10, 8, 12}, true, textures),
            colorIndex,
            0.04F
        );
        addFarmOverlayFace(
            new Vector3f(4.0F, 4.0F, 16.0F),
            new Vector3f(12.0F, 12.0F, 16.0F),
            new FarmOverlayFace(Direction.SOUTH, new float[]{10, 10, 12, 12}, true, textures),
            colorIndex,
            0.02F
        );
        addFarmOverlayFace(
            new Vector3f(0.0F, 4.0F, 4.0F),
            new Vector3f(0.0F, 12.0F, 12.0F),
            new FarmOverlayFace(Direction.WEST, new float[]{12, 10, 14, 12}, true, textures),
            colorIndex,
            0.02F
        );
        addFarmOverlayFace(
            new Vector3f(16.0F, 4.0F, 4.0F),
            new Vector3f(16.0F, 12.0F, 12.0F),
            new FarmOverlayFace(Direction.EAST, new float[]{8, 10, 10, 12}, true, textures),
            colorIndex,
            0.02F
        );
    }

    private void addFarmOverlayElement(
            Vector3f from,
            Vector3f to,
            int colorIndex,
            FarmOverlayFace... elementFaces) {
        for (FarmOverlayFace elementFace : elementFaces) {
            addFarmOverlayFace(from, to, elementFace, colorIndex);
        }
    }

    private void addFarmOverlayFace(
            Vector3f from,
            Vector3f to,
            FarmOverlayFace elementFace,
            int colorIndex) {
        addFarmOverlayFace(from, to, elementFace, colorIndex, 0.02F);
    }

    private void addFarmOverlayFace(
            Vector3f from,
            Vector3f to,
            FarmOverlayFace elementFace,
            int colorIndex,
            float offset) {
        // The farm material is rendered as a full cube beneath this frame.
        // Move each overlay face a tiny amount outward to prevent z-fighting.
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

        BlockFaceUV uvFace = new BlockFaceUV(elementFace.uv, 0);
        BlockElementFace face = new BlockElementFace(
            elementFace.cullFace ? elementFace.direction : null,
            colorIndex,
            "",
            uvFace
        );

        BakedQuad quad = FACE_BAKERY.bakeQuad(
            faceFrom,
            faceTo,
            face,
            elementFace.textures[elementFace.direction.ordinal()],
            elementFace.direction,
            BlockModelRotation.X0_Y0,
            null,
            true,
            MODEL_LOCATION
        );

        currentModel.addQuad(
            elementFace.cullFace ? elementFace.direction : null,
            quad
        );
    }

    private static final class FarmOverlayFace {
        private final Direction direction;
        private final float[] uv;
        private final boolean cullFace;
        private final TextureAtlasSprite[] textures;

        private FarmOverlayFace(
                Direction direction,
                float[] uv,
                boolean cullFace,
                TextureAtlasSprite[] textures) {
            this.direction = direction;
            this.uv = uv;
            this.cullFace = cullFace;
            this.textures = textures;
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

    /**
     * Adds a full-cube texture layer slightly outside the base cube so
     * transparent overlay pixels do not z-fight with the base texture.
     */
    public void addBlockModelLayer(
        TextureAtlasSprite[] textures,
        int colorIndex,
        float offset
    ) {
        setColorIndex(colorIndex);
        for (Direction facing : Direction.values()) {
            addFace(facing, textures[facing.ordinal()], offset);
        }
    }

    @Override
    public void addFace(Direction facing, TextureAtlasSprite sprite) {
        addFace(facing, sprite, 0.0F, true);
    }

    private void addFace(
        Direction facing,
        TextureAtlasSprite sprite,
        float offset
    ) {
        addFace(facing, sprite, offset, true);
    }

    private void addFace(
        Direction facing,
        TextureAtlasSprite sprite,
        float offset,
        boolean shade
    ) {
        TextureAtlasSprite missingSprite = Minecraft.getInstance()
            .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
            .apply(MissingTextureAtlasSprite.getLocation());

        if (sprite != missingSprite) {
            faces.add(new ModelBakerFace(facing, colorIndex, sprite, offset, shade));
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

            Vector3f faceFrom = new Vector3f(POS_FROM);
            Vector3f faceTo = new Vector3f(POS_TO);

            switch (facing) {
                case DOWN -> {
                    faceFrom.y -= face.offset;
                    faceTo.y -= face.offset;
                }
                case UP -> {
                    faceFrom.y += face.offset;
                    faceTo.y += face.offset;
                }
                case NORTH -> {
                    faceFrom.z -= face.offset;
                    faceTo.z -= face.offset;
                }
                case SOUTH -> {
                    faceFrom.z += face.offset;
                    faceTo.z += face.offset;
                }
                case WEST -> {
                    faceFrom.x -= face.offset;
                    faceTo.x -= face.offset;
                }
                case EAST -> {
                    faceFrom.x += face.offset;
                    faceTo.x += face.offset;
                }
            }

            BakedQuad quad = FACE_BAKERY.bakeQuad(
                faceFrom,
                faceTo,
                partFace,
                face.sprite,
                facing,
                modelRotation,
                null,
                face.shade,
                MODEL_LOCATION
            );

            // Block models keep face-cull directions. Inventory models must
            // expose every cube face as a general quad because item rendering
            // requests only side == null. Storing these faces as directional
            // quads can leave the inventory model with no usable cube geometry.
            currentModel.addQuad(
                flip || face.general ? null : facing,
                quad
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
