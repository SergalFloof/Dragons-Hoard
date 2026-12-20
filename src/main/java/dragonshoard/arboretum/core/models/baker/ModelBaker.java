package dragonshoard.arboretum.core.models.baker;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;

import dragonshoard.arboretum.api.core.IModelBaker;
import dragonshoard.arboretum.api.core.IModelBakerModel;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.debug.ModelPathDiagnostics;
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
    	    new ResourceLocation(Constants.MOD_ID, "model_baker");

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

        ModelPathDiagnostics.logMessage(
                "MODEL BAKER ADD FACE"
                + " | FACE: " + facing
                + " | TINT: " + colorIndex
                + " | SPRITE: " + (sprite == null ? "NULL" : sprite.contents().name())
                + " | MISSING SPRITE: " + (sprite == missingSprite)
        );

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

        // Add post-models after the generated faces.
        for (Pair<BlockState, BakedModel> bakedModel : bakedModelsPost) {
            currentModel.addModelQuadsPost(bakedModel);
        }

        ModelPathDiagnostics.logMessage(
                "MODEL BAKER FINISHED"
                + " | ITEM: " + flip
                + " | GENERATED FACES: " + faces.size()
                + " | PRE MODELS: " + bakedModels.size()
                + " | POST MODELS: " + bakedModelsPost.size()
        );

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
