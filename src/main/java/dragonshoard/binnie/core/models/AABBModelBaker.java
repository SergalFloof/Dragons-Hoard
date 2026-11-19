
package dragonshoard.binnie.core.models;

import dragonshoard.forestry.api.core.IModelBaker;
import dragonshoard.forestry.api.core.IModelBakerModel;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.models.baker.ModelBakerFace;
import dragonshoard.forestry.core.models.baker.ModelBakerModel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockFaceUV;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.BlockModelRotation;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import org.apache.commons.lang3.tuple.Pair;
import org.joml.Vector3f;

import javax.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

@OnlyIn(Dist.CLIENT)
public class AABBModelBaker implements IModelBaker {

    protected final FaceBakery faceBakery = new FaceBakery();

    private final List<BoundModelBakerFace> faces = new ArrayList<>();

    private final List<Pair<BlockState, BakedModel>> bakedModels =
        new ArrayList<>();

    private final List<Pair<BlockState, BakedModel>> bakedModelsPost =
        new ArrayList<>();

    protected AABB modelBounds;

    protected final ModelBakerModel currentModel = new ModelBakerModel(
    	    BlockModelRotation.X0_Y0,
    	    Minecraft.getInstance()
    	        .getModelManager()
    	        .getMissingModel()
    	        .getParticleIcon()
    	);

    protected int colorIndex = -1;

    public AABBModelBaker() {
        this(new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D));
    }

    public AABBModelBaker(AABB modelBounds) {
        this.modelBounds = modelBounds;
    }

    public void setModelBounds(AABB modelBounds) {
        this.modelBounds = modelBounds;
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
            new TextureAtlasSprite[] {
                texture, texture, texture,
                texture, texture, texture
            },
            colorIndex
        );
    }

    @Override
    public void addBlockModel(
        @Nullable BlockPos pos,
        TextureAtlasSprite[] sprites,
        int colorIndex
    ) {
        setColorIndex(colorIndex);

        Level level = Minecraft.getInstance().level;

        if (pos != null && level != null) {
            BlockState blockState = level.getBlockState(pos);

            for (Direction facing : Direction.values()) {
                if (Block.shouldRenderFace(
                    blockState,
                    level,
                    pos,
                    facing,
                    pos.relative(facing)
                )) {
                    addFace(facing, sprites[facing.ordinal()]);
                }
            }
        } else {
            for (Direction facing : Direction.values()) {
                addFace(facing, sprites[facing.ordinal()]);
            }
        }
    }

    @Override
    public void addBlockModel(
        @Nullable BlockPos pos,
        TextureAtlasSprite sprite,
        int colorIndex
    ) {
        addBlockModel(
            pos,
            new TextureAtlasSprite[] {
                sprite, sprite, sprite,
                sprite, sprite, sprite
            },
            colorIndex
        );
    }

    @Override
    public void addBakedModel(
        @Nullable BlockState state,
        BakedModel model
    ) {
        if (model != null) {
            bakedModels.add(Pair.of(state, model));
        }
    }

    @Override
    public void addBakedModelPost(
        @Nullable BlockState state,
        BakedModel model
    ) {
        bakedModelsPost.add(Pair.of(state, model));
    }

    protected float[] getFaceUvs(
        Direction face,
        Vector3f to,
        Vector3f from
    ) {
        float minU;
        float minV;
        float maxU;
        float maxV;

        switch (face) {
            case SOUTH:
            case NORTH:
                minU = from.x;
                minV = from.y;
                maxU = to.x;
                maxV = to.y;
                break;

            case WEST:
            case EAST:
                minU = from.z;
                minV = from.y;
                maxU = to.z;
                maxV = to.y;
                break;

            case UP:
            case DOWN:
                minU = from.x;
                minV = from.z;
                maxU = to.x;
                maxV = to.z;
                break;

            default:
                minU = 0.0F;
                minV = 0.0F;
                maxU = 16.0F;
                maxV = 16.0F;
                break;
        }

        if (minU < 0.0F || maxU > 16.0F) {
            minU = 0.0F;
            maxU = 16.0F;
        }

        if (minV < 0.0F || maxV > 16.0F) {
            minV = 0.0F;
            maxV = 16.0F;
        }

        minU = 16.0F - minU;
        minV = 16.0F - minV;
        maxU = 16.0F - maxU;
        maxV = 16.0F - maxV;

        return new float[] {
            minU,
            minV,
            maxU,
            maxV
        };
    }

    @Override
    public void addFace(Direction facing, TextureAtlasSprite sprite) {
        if (sprite == null) {
            return;
        }

        faces.add(
            new BoundModelBakerFace(
                facing,
                colorIndex,
                sprite,
                modelBounds
            )
        );
    }

    @Override
    public IModelBakerModel bakeModel(boolean flip) {
        ModelState modelState = flip
            ? BlockModelRotation.X0_Y180
            : BlockModelRotation.X0_Y0;

        // Add the existing baked models first.
        for (Pair<BlockState, BakedModel> bakedModel : bakedModels) {
            currentModel.addModelQuads(bakedModel);
        }

        for (Pair<BlockState, BakedModel> bakedModel : bakedModelsPost) {
            currentModel.addModelQuadsPost(bakedModel);
        }

        // Bake the custom AABB faces.
        for (BoundModelBakerFace face : faces) {
            AABB bounds = face.modelBounds;

            Vector3f from = new Vector3f(
                (float) (bounds.minX * 16.0D),
                (float) (bounds.minY * 16.0D),
                (float) (bounds.minZ * 16.0D)
            );

            Vector3f to = new Vector3f(
                (float) (bounds.maxX * 16.0D),
                (float) (bounds.maxY * 16.0D),
                (float) (bounds.maxZ * 16.0D)
            );

            Direction facing = face.face;

            float[] uvs = getFaceUvs(facing, to, from);

            BlockFaceUV uv = new BlockFaceUV(uvs, 0);

            BlockElementFace blockFace = new BlockElementFace(
                facing,
                face.colorIndex,
                "",
                uv
            );

            BakedQuad bakedQuad = faceBakery.bakeQuad(
                from,
                to,
                blockFace,
                face.sprite,
                facing,
                modelState,
                null,
                true,
                new ResourceLocation("dragonshoard", "aabb_model")
            );

            currentModel.addQuad(facing, bakedQuad);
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

    private static class BoundModelBakerFace extends ModelBakerFace {

        protected final AABB modelBounds;
        protected final TextureAtlasSprite sprite;

        public BoundModelBakerFace(
            Direction face,
            int colorIndex,
            TextureAtlasSprite sprite,
            AABB modelBounds
        ) {
            super(face, colorIndex, sprite);

            this.modelBounds = modelBounds;
            this.sprite = sprite;
        }
    }
}
