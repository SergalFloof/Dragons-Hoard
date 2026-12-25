
package dragonshoard.misc.pipes.client.model;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import org.joml.Vector3f;

import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.registries.BuiltInRegistries;

import dragonshoard.api.pipes.core.EnumPipeColourType;
import dragonshoard.api.pipes.core.IItemPipe;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeFaceTex;
import dragonshoard.core.client.model.ModelItemSimple;
import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.core.client.model.MutableVertex;
import dragonshoard.core.util.SpriteUtil;
import dragonshoard.misc.pipes.client.PipeSprites;

public enum ModelPipeItem implements BakedModel {
    INSTANCE;

    private static final int INDEX_TOP = 0;
    private static final int INDEX_CENTER = 1;
    private static final int INDEX_BOTTOM = 2;

    private static final MutableQuad[] QUADS_SAME;
    private static final MutableQuad[][] QUADS_DIFFERENT;
    private static final MutableQuad[] QUADS_COLOUR;

    /**
     * Creates a lightweight item model for this pipe definition.
     *
     * Sprite lookup is deliberately delayed until the item override resolves.
     * ModelEvent.ModifyBakingResult runs before the block atlas is ready, so
     * resolving sprites while registering the model can return null.
     */
    public static BakedModel create(PipeDefinition definition) {
        return new DefinitionModel(definition);
    }

    private static BakedModel createItemModel(
            PipeDefinition definition,
            int colour,
            long trace
    ) {
        PipeModelPipelineLog.log(trace, "ITEM_MODEL_BUILD_INPUT",
                PipeModelPipelineLog.describe(definition)
                        + "; stackDamageColour=" + colour
                        + "; generator=" + PipeModelCacheBase.generator.getClass().getName());

        TextureAtlasSprite[] sprites =
                PipeModelCacheBase.generator.getItemSprites(definition);

        PipeModelPipelineLog.log(trace, "ITEM_MODEL_SPRITES_RECEIVED",
                "spriteArray=" + (sprites == null ? "null" : sprites.length)
                        + "; " + describeSprites(sprites));

        List<BakedQuad> quads = getQuads(
                definition.itemModelCenter,
                definition.itemModelTop,
                definition.itemModelBottom,
                sprites,
                colour,
                definition.getColourType()
        );

        ModelItemSimple model = new ModelItemSimple(
                quads,
                ModelItemSimple.TRANSFORM_BLOCK,
                true
        );

        PipeModelPipelineLog.log(trace, "ITEM_MODEL_BUILD_OUTPUT",
                "quadCount=" + quads.size()
                        + "; particleSprite=" + spriteName(model.getParticleIcon())
                        + "; gui3d=" + model.isGui3d()
                        + "; blockLight=" + model.usesBlockLight());
        return new TraceItemModel(model, trace);
    }

    private static final class TraceItemModel implements BakedModel {
        private final BakedModel delegate;
        private final long trace;
        private final AtomicBoolean firstRenderRequest = new AtomicBoolean();

        private TraceItemModel(BakedModel delegate, long trace) {
            this.delegate = delegate;
            this.trace = trace;
        }

        @Override
        public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
            List<BakedQuad> quads = delegate.getQuads(state, side, random);
            logRenderRequest("vanilla", state, side, null, quads);
            return quads;
        }

        @Override
        public List<BakedQuad> getQuads(
                BlockState state,
                Direction side,
                RandomSource random,
                ModelData modelData,
                RenderType renderType
        ) {
            List<BakedQuad> quads = delegate.getQuads(
                    state, side, random, modelData, renderType);
            logRenderRequest("forge", state, side, renderType, quads);
            return quads;
        }

        private void logRenderRequest(
                String path,
                BlockState state,
                Direction side,
                RenderType renderType,
                List<BakedQuad> quads
        ) {
            // Block-model queries are made once per face and legitimately
            // return no item quads. The inventory/hand item pass uses side=null.
            if (side == null && firstRenderRequest.compareAndSet(false, true)) {
                PipeModelPipelineLog.log(trace, "ITEM_RENDER_FINAL",
                        "path=" + path
                                + "; state=" + state
                                + "; side=null"
                                + "; renderType=" + renderType
                                + "; finalQuadCount=" + (quads == null ? "null" : quads.size())
                                + "; delegate=" + delegate.getClass().getName());
            }
        }

        @Override public boolean useAmbientOcclusion() { return delegate.useAmbientOcclusion(); }
        @Override public boolean isGui3d() { return delegate.isGui3d(); }
        @Override public boolean usesBlockLight() { return delegate.usesBlockLight(); }
        @Override public boolean isCustomRenderer() { return delegate.isCustomRenderer(); }
        @Override public TextureAtlasSprite getParticleIcon() { return delegate.getParticleIcon(); }
        @Override public ItemTransforms getTransforms() { return delegate.getTransforms(); }
        @Override public ItemOverrides getOverrides() { return ItemOverrides.EMPTY; }
    }

    private static final class DefinitionModel implements BakedModel {
        private final ItemOverrides overrides;

        private DefinitionModel(PipeDefinition definition) {
            PipeModelPipelineLog.logCurrent("DEFINITION_MODEL_CREATED",
                    PipeModelPipelineLog.describe(definition));
            this.overrides = new ItemOverrides() {
                @Override
                public BakedModel resolve(
                        BakedModel originalModel,
                        ItemStack stack,
                        ClientLevel level,
                        LivingEntity entity,
                        int seed
                ) {
                    ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    long trace = PipeModelPipelineLog.beginOnce(
                            "item:" + itemId + ":" + stack.getDamageValue(),
                            "ITEM_OVERRIDE_RESOLVE",
                            "item=" + itemId
                                    + "; damage=" + stack.getDamageValue()
                                    + "; count=" + stack.getCount()
                                    + "; levelPresent=" + (level != null)
                                    + "; entity=" + (entity == null ? "null" : entity.getClass().getName())
                                    + "; " + PipeModelPipelineLog.describe(definition)
                    );

                    if (trace == 0L) {
                        return createItemModel(definition, stack.getDamageValue(), 0L);
                    }

                    try {
                        BakedModel resolved = createItemModel(
                                definition, stack.getDamageValue(), trace);
                        PipeModelPipelineLog.end(trace, "ITEM_OVERRIDE_RESOLVE_END",
                                "resolvedModel=" + resolved.getClass().getName());
                        return resolved;
                    } catch (RuntimeException exception) {
                        PipeModelPipelineLog.log(trace, "ITEM_OVERRIDE_FAILURE",
                                exception.getClass().getName() + ": " + exception.getMessage());
                        PipeModelPipelineLog.end(trace, "ITEM_OVERRIDE_ABORT",
                                "model resolution failed");
                        throw exception;
                    }
                }
            };
        }

        @Override
        public List<BakedQuad> getQuads(
                net.minecraft.world.level.block.state.BlockState state,
                Direction side,
                RandomSource random
        ) {
            return List.of();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return true;
        }

        @Override
        public boolean isGui3d() {
            return true;
        }

        @Override
        public boolean usesBlockLight() {
            return true;
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return PipeSprites.PIPE_PARTICLE.getSprite();
        }

        @Override
        public ItemTransforms getTransforms() {
            return ModelItemSimple.TRANSFORM_BLOCK;
        }

        @Override
        public ItemOverrides getOverrides() {
            return overrides;
        }
    }

    private static String describeSprites(TextureAtlasSprite[] sprites) {
        if (sprites == null) return "null";
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < sprites.length; i++) {
            if (i > 0) result.append(", ");
            result.append(i).append('=').append(spriteName(sprites[i]));
        }
        return result.append(']').toString();
    }

    private static String spriteName(TextureAtlasSprite sprite) {
        return sprite == null ? "<null>" : sprite.contents().name().toString();
    }

    static {
        QUADS_SAME = new MutableQuad[6];

        Vector3f center = new Vector3f(0.5F, 0.5F, 0.5F);
        Vector3f radius = new Vector3f(0.25F, 0.5F, 0.25F);

        UvFace uvsY = UvFace.from16(4, 4, 12, 12);
        UvFace uvsXZ = UvFace.from16(4, 0, 12, 16);

        for (Direction face : Direction.values()) {
            UvFace uvs = face.getAxis() == Direction.Axis.Y ? uvsY : uvsXZ;
            QUADS_SAME[face.ordinal()] = createFace(face, center, radius, uvs);
        }

        QUADS_DIFFERENT = new MutableQuad[3][];

        {
            MutableQuad[] cube = new MutableQuad[6];

            center = new Vector3f(0.5F, 0.875F, 0.5F);
            radius = new Vector3f(0.25F, 0.125F, 0.25F);

            uvsY = UvFace.from16(4, 4, 12, 12);
            uvsXZ = UvFace.from16(4, 0, 12, 4);

            for (Direction face : Direction.values()) {
                if (face == Direction.DOWN) {
                    continue;
                }

                UvFace uvs = face.getAxis() == Direction.Axis.Y ? uvsY : uvsXZ;
                cube[face.ordinal()] = createFace(face, center, radius, uvs);
            }

            QUADS_DIFFERENT[INDEX_TOP] = cube;
        }

        {
            MutableQuad[] cube = new MutableQuad[6];

            center = new Vector3f(0.5F, 0.5F, 0.5F);
            radius = new Vector3f(0.25F, 0.25F, 0.25F);

            UvFace uvs = UvFace.from16(4, 4, 12, 12);

            for (Direction face : Direction.values()) {
                if (face.getAxis() == Direction.Axis.Y) {
                    continue;
                }

                cube[face.ordinal()] = createFace(face, center, radius, uvs);
            }

            QUADS_DIFFERENT[INDEX_CENTER] = cube;
        }

        {
            MutableQuad[] cube = new MutableQuad[6];

            center = new Vector3f(0.5F, 0.125F, 0.5F);
            radius = new Vector3f(0.25F, 0.125F, 0.25F);

            uvsY = UvFace.from16(4, 4, 12, 12);
            uvsXZ = UvFace.from16(4, 12, 12, 16);

            for (Direction face : Direction.values()) {
                if (face == Direction.UP) {
                    continue;
                }

                UvFace uvs = face.getAxis() == Direction.Axis.Y ? uvsY : uvsXZ;
                cube[face.ordinal()] = createFace(face, center, radius, uvs);
            }

            QUADS_DIFFERENT[INDEX_BOTTOM] = cube;
        }

        QUADS_COLOUR = new MutableQuad[6];

        center = new Vector3f(0.5F, 0.5F, 0.5F);
        radius = new Vector3f(0.24F, 0.49F, 0.24F);

        uvsY = UvFace.from16(4, 4, 12, 12);
        uvsXZ = UvFace.from16(4, 0, 12, 16);

        for (Direction face : Direction.values()) {
            UvFace uvs = face.getAxis() == Direction.Axis.Y ? uvsY : uvsXZ;
            QUADS_COLOUR[face.ordinal()] = createFace(face, center, radius, uvs);
        }
    }

    private static MutableQuad createFace(
            Direction face,
            Vector3f center,
            Vector3f radius,
            UvFace uv
    ) {
        MutableQuad quad = new MutableQuad();
        quad.setFace(face);

        float x0 = center.x - radius.x;
        float x1 = center.x + radius.x;
        float y0 = center.y - radius.y;
        float y1 = center.y + radius.y;
        float z0 = center.z - radius.z;
        float z1 = center.z + radius.z;

        float[][] positions;

        switch (face) {
            case DOWN:
                positions = new float[][] {
                    { x0, y0, z1 }, { x0, y0, z0 },
                    { x1, y0, z0 }, { x1, y0, z1 }
                };
                break;
            case UP:
                positions = new float[][] {
                    { x0, y1, z0 }, { x0, y1, z1 },
                    { x1, y1, z1 }, { x1, y1, z0 }
                };
                break;
            case NORTH:
                positions = new float[][] {
                    { x1, y0, z0 }, { x1, y1, z0 },
                    { x0, y1, z0 }, { x0, y0, z0 }
                };
                break;
            case SOUTH:
                positions = new float[][] {
                    { x0, y0, z1 }, { x0, y1, z1 },
                    { x1, y1, z1 }, { x1, y0, z1 }
                };
                break;
            case WEST:
                positions = new float[][] {
                    { x0, y0, z0 }, { x0, y1, z0 },
                    { x0, y1, z1 }, { x0, y0, z1 }
                };
                break;
            case EAST:
                positions = new float[][] {
                    { x1, y0, z1 }, { x1, y1, z1 },
                    { x1, y1, z0 }, { x1, y0, z0 }
                };
                break;
            default:
                throw new IllegalArgumentException("Unsupported face: " + face);
        }

        float[][] tex = {
            { uv.minU, uv.maxV },
            { uv.minU, uv.minV },
            { uv.maxU, uv.minV },
            { uv.maxU, uv.maxV }
        };

        MutableVertex[] vertices = {
        	    quad.vertex_0,
        	    quad.vertex_1,
        	    quad.vertex_2,
        	    quad.vertex_3
        	};

        	for (int i = 0; i < vertices.length; i++) {
        	    vertices[i].positionf(
        	            positions[i][0],
        	            positions[i][1],
        	            positions[i][2]
        	    );

        	    vertices[i].texf(tex[i][0], tex[i][1]);
        	}

        quad.normalf(
                face.getStepX(),
                face.getStepY(),
                face.getStepZ()
        );

        return quad;
    }

    private static List<BakedQuad> getQuads(
            PipeFaceTex center,
            PipeFaceTex top,
            PipeFaceTex bottom,
            TextureAtlasSprite[] sprites,
            int colour,
            EnumPipeColourType colourType
    ) {
        List<BakedQuad> quads = new ArrayList<>();

        PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_INPUT",
                "center=" + PipeModelPipelineLog.describe(center)
                        + "; top=" + PipeModelPipelineLog.describe(top)
                        + "; bottom=" + PipeModelPipelineLog.describe(bottom)
                        + "; spriteArray=" + (sprites == null ? "null" : sprites.length)
                        + "; colourDamage=" + colour
                        + "; colourType=" + colourType);

        if (center == top && center == bottom) {
            PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_SECTION",
                    "section=uniform; face=" + PipeModelPipelineLog.describe(center));
            addQuads(QUADS_SAME, sprites, quads, center);
        } else {
            PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_SECTION",
                    "section=bottom; face=" + PipeModelPipelineLog.describe(bottom));
            addQuads(QUADS_DIFFERENT[INDEX_BOTTOM], sprites, quads, bottom);

            PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_SECTION",
                    "section=center; face=" + PipeModelPipelineLog.describe(center));
            addQuads(QUADS_DIFFERENT[INDEX_CENTER], sprites, quads, center);

            PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_SECTION",
                    "section=top; face=" + PipeModelPipelineLog.describe(top));
            addQuads(QUADS_DIFFERENT[INDEX_TOP], sprites, quads, top);
        }

        if (colour > 0 && colour <= 16) {
            DyeColor dyeColor = DyeColor.byId(colour - 1);
            int rgb = 0xFF000000 | swapRedBlue(dyeColor.getFireworkColor());

            if (colourType == EnumPipeColourType.TRANSLUCENT) {
                addQuadsColoured(
                        QUADS_COLOUR,
                        quads,
                        PipeSprites.PIPE_COLOUR.getSprite(),
                        rgb
                );
            } else if (colourType == EnumPipeColourType.BORDER_OUTER) {
                addQuadsColoured(
                        QUADS_SAME,
                        quads,
                        PipeSprites.PIPE_COLOUR_BORDER_OUTER.getSprite(),
                        rgb
                );
            } else if (colourType == EnumPipeColourType.BORDER_INNER) {
                addQuadsColoured(
                        QUADS_SAME,
                        quads,
                        PipeSprites.PIPE_COLOUR_BORDER_INNER.getSprite(),
                        rgb
                );
            }
        }

        PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_OUTPUT",
                "quadCount=" + quads.size());
        return quads;
    }

    private static int swapRedBlue(int colour) {
        return (colour & 0xFF00FF00)
                | ((colour & 0x000000FF) << 16)
                | ((colour & 0x00FF0000) >>> 16);
    }

    private static void addQuads(
            MutableQuad[] from,
            TextureAtlasSprite[] sprites,
            List<BakedQuad> to,
            PipeFaceTex face
    ) {
        MutableQuad copy = new MutableQuad();

        for (int i = 0; i < face.getCount(); i++) {
            int colour = face.getColour(i);
            int spriteIndex = face.getTexture(i);
            TextureAtlasSprite sprite = getSprite(sprites, spriteIndex);
            PipeModelPipelineLog.logCurrent("ITEM_GEOMETRY_SPRITE_USE",
                    "faceTextureIndex=" + spriteIndex
                            + "; spriteArrayLength=" + (sprites == null ? "null" : sprites.length)
                            + "; indexInRange=" + (sprites != null && spriteIndex >= 0 && spriteIndex < sprites.length)
                            + "; resolvedSprite=" + spriteName(sprite)
                            + "; sourceQuadCount=" + from.length
                            + "; vertexColour=" + colour);

            for (MutableQuad quad : from) {
                if (quad == null) {
                    continue;
                }

                copy.copyFrom(quad);
                copy.texFromSprite(sprite);
                copy.colouri(colour);
                to.add(copy.toBakedItem());
            }
        }
    }

    private static TextureAtlasSprite getSprite(
            TextureAtlasSprite[] sprites,
            int spriteIndex
    ) {
        if (sprites == null || spriteIndex < 0 || spriteIndex >= sprites.length) {
            return SpriteUtil.missingSprite();
        }

        return sprites[spriteIndex];
    }

    private static void addQuadsColoured(
            MutableQuad[] from,
            List<BakedQuad> to,
            TextureAtlasSprite sprite,
            int colour
    ) {
        PipeModelPipelineLog.logCurrent("ITEM_COLOUR_OVERLAY",
                "sprite=" + spriteName(sprite)
                        + "; sourceQuadCount=" + from.length
                        + "; colour=" + colour);

        for (MutableQuad quad : from) {
            if (quad == null) {
                continue;
            }

            MutableQuad copy = new MutableQuad(quad);
            copy.texFromSprite(sprite);
            copy.colouri(colour);
            to.add(copy.toBakedItem());
        }
    }

    @Override
    public List<BakedQuad> getQuads(
            net.minecraft.world.level.block.state.BlockState state,
            Direction side,
            RandomSource random
    ) {
        return List.of();
    }

    @Override
    public boolean useAmbientOcclusion() {
        return false;
    }

    @Override
    public boolean isGui3d() {
        return false;
    }

    @Override
    public boolean usesBlockLight() {
        return false;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return PipeSprites.PIPE_PARTICLE.getSprite();
    }

    @Override
    public ItemTransforms getTransforms() {
        return ItemTransforms.NO_TRANSFORMS;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    private static final class UvFace {
        final float minU;
        final float minV;
        final float maxU;
        final float maxV;

        UvFace(float minU, float minV, float maxU, float maxV) {
            this.minU = minU;
            this.minV = minV;
            this.maxU = maxU;
            this.maxV = maxV;
        }

        static UvFace from16(int minU, int minV, int maxU, int maxV) {
            return new UvFace(
                    minU / 16.0F,
                    minV / 16.0F,
                    maxU / 16.0F,
                    maxV / 16.0F
            );
        }
    }
}
