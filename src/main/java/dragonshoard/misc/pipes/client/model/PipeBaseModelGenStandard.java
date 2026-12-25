
package dragonshoard.misc.pipes.client.model;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import javax.annotation.Nullable;

import org.joml.Vector3f;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.inventory.InventoryMenu;

import dragonshoard.api.pipes.core.EnumPipeColourType;
import dragonshoard.api.pipes.core.PipeApi;
import dragonshoard.api.pipes.core.PipeDefinition;
import dragonshoard.api.pipes.core.PipeFaceTex;
import dragonshoard.core.client.model.MutableQuad;
import dragonshoard.core.client.model.MutableVertex;
import dragonshoard.core.util.SpriteUtil;
import dragonshoard.misc.pipes.client.PipeSprites;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseCutoutKey;
import dragonshoard.misc.pipes.client.model.PipeModelCacheBase.PipeBaseTranslucentKey;

public enum PipeBaseModelGenStandard implements IPipeBaseModelGen {
    INSTANCE;

    private static final Map<PipeDefinition, TextureAtlasSprite[]> SPRITES =
            new IdentityHashMap<>();

    private static final MutableQuad[][][] QUADS;
    private static final MutableQuad[][][] QUADS_COLOURED;

    private static final float COLOUR_OFFSET = 0.01F;

    private static final int[][] UV_ROTATIONS = {
            { 2, 0, 3, 3 },
            { 0, 2, 1, 1 },
            { 2, 0, 0, 2 },
            { 0, 2, 2, 0 },
            { 3, 3, 0, 2 },
            { 1, 1, 2, 0 }
    };

    private static final UvFace[] CONNECTED_UVS = {
            UvFace.from16(4, 0, 12, 4),
            UvFace.from16(4, 12, 12, 16),
            UvFace.from16(0, 4, 4, 12),
            UvFace.from16(12, 4, 16, 12)
    };

    private static final int[][] UV_TYPE_INDICES = {
            { 0, 0, 1, 0, 2, 3 },
            { 0, 0, 0, 1, 2, 3 },
            { 1, 0, 0, 0, 3, 2 },
            { 1, 0, 0, 0, 2, 3 },
            { 1, 0, 2, 3, 0, 0 },
            { 1, 0, 3, 2, 0, 0 }
    };

    static {
        QUADS = new MutableQuad[2][][];
        QUADS_COLOURED = new MutableQuad[2][][];

        QUADS[0] = new MutableQuad[6][2];
        QUADS_COLOURED[0] = new MutableQuad[6][2];

        Vector3f center = new Vector3f(0.5F, 0.5F, 0.5F);
        Vector3f radius = new Vector3f(0.25F, 0.25F, 0.25F);

        UvFace centerUv = UvFace.from16(4, 4, 12, 12);

        for (Direction face : Direction.values()) {
            MutableQuad quad = createFace(face, center, radius, centerUv);
            quad.setCalculatedDiffuse();

            QUADS[0][face.ordinal()][0] = quad;
            duplicateDarker(QUADS[0][face.ordinal()]);

            MutableQuad[] coloured = createDoubleFace(
                    face,
                    center,
                    radius,
                    centerUv
            );

            for (MutableQuad q : coloured) {
                q.translatef(
                        -face.getStepX() * COLOUR_OFFSET,
                        -face.getStepY() * COLOUR_OFFSET,
                        -face.getStepZ() * COLOUR_OFFSET
                );
            }

            QUADS_COLOURED[0][face.ordinal()] = coloured;
        }

        QUADS[1] = new MutableQuad[6][8];
        QUADS_COLOURED[1] = new MutableQuad[6][8];

        for (Direction side : Direction.values()) {
            center = new Vector3f(
                    0.5F + side.getStepX() * 0.375F,
                    0.5F + side.getStepY() * 0.375F,
                    0.5F + side.getStepZ() * 0.375F
            );

            radius = new Vector3f(
                    side.getAxis() == Direction.Axis.X ? 0.125F : 0.25F,
                    side.getAxis() == Direction.Axis.Y ? 0.125F : 0.25F,
                    side.getAxis() == Direction.Axis.Z ? 0.125F : 0.25F
            );

            int index = 0;

            for (Direction face : Direction.values()) {
                if (face.getAxis() == side.getAxis()) {
                    continue;
                }

                MutableQuad quad = createFace(
                        face,
                        center,
                        radius,
                        CONNECTED_UVS[index]
                );

                quad.rotateTextureUp(
                        UV_ROTATIONS[side.ordinal()][index]
                );

                MutableQuad coloured = new MutableQuad(quad);

                quad.setCalculatedDiffuse();

                QUADS[1][side.ordinal()][index] = quad;

                coloured.translatef(
                        -face.getStepX() * COLOUR_OFFSET,
                        -face.getStepY() * COLOUR_OFFSET,
                        -face.getStepZ() * COLOUR_OFFSET
                );

                QUADS_COLOURED[1][side.ordinal()][index] = coloured;
                index++;
            }

            duplicateDarker(QUADS[1][side.ordinal()]);
            duplicateInverted(QUADS_COLOURED[1][side.ordinal()]);
        }
    }

    /** Clears atlas sprite references before a resource reload rebuilds the block atlas. */
    public static void clearSpriteCache() {
        SPRITES.clear();
    }

    @Override
    public TextureAtlasSprite[] getItemSprites(PipeDefinition definition) {
        TextureAtlasSprite[] cached = SPRITES.get(definition);
        boolean cacheHit = cached != null
                && !containsMissingSprite(cached);

        PipeModelPipelineLog.logCurrent("TEXTURE_LOOKUP_START",
                "cacheHit=" + cacheHit
                        + "; discardedIncompleteCache=" + (cached != null && !cacheHit)
                        + "; " + PipeModelPipelineLog.describe(definition)
                        + "; atlas=" + InventoryMenu.BLOCK_ATLAS);

        if (cacheHit) {
            PipeModelPipelineLog.logCurrent("TEXTURE_LOOKUP_COMPLETE",
                    "cacheHit=true; resolvedCount=" + cached.length
                            + "; sprites=" + describeSpriteArray(cached));
            return cached;
        }

        // A lookup made before the block atlas finishes stitching can return
        // missingno. Never retain that result: a later item render must retry.
        TextureAtlasSprite[] sprites =
                new TextureAtlasSprite[definition.textures.length];

        for (int i = 0; i < sprites.length; i++) {
            String texturePath = definition.textures[i];
            ResourceLocation location = ResourceLocation.tryParse(texturePath);

            if (location == null) {
                sprites[i] = SpriteUtil.missingSprite();
                PipeModelPipelineLog.logCurrent("TEXTURE_LOOKUP_INVALID",
                        "index=" + i + "; rawPath=" + texturePath
                                + "; fallback=" + describeSprite(sprites[i]));
            } else {
                sprites[i] = Minecraft.getInstance()
                        .getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        .apply(location);

                PipeModelPipelineLog.logCurrent("TEXTURE_LOOKUP_RESULT",
                        "index=" + i
                                + "; rawPath=" + texturePath
                                + "; resource=" + location
                                + "; sprite=" + describeSprite(sprites[i])
                                + "; isMissingSprite=" + (sprites[i] == SpriteUtil.missingSprite()));
            }
        }

        boolean complete = !containsMissingSprite(sprites);
        if (complete) {
            SPRITES.put(definition, sprites);
        } else {
            SPRITES.remove(definition);
        }

        PipeModelPipelineLog.logCurrent("TEXTURE_LOOKUP_COMPLETE",
                "cacheHit=false; cached=" + complete
                        + "; resolvedCount=" + sprites.length
                        + "; sprites=" + describeSpriteArray(sprites));
        return sprites;
    }

    private static boolean containsMissingSprite(TextureAtlasSprite[] sprites) {
        if (sprites == null) {
            return true;
        }

        for (TextureAtlasSprite sprite : sprites) {
            if (sprite == null || sprite == SpriteUtil.missingSprite()) {
                return true;
            }
        }

        return false;
    }

    private static String describeSpriteArray(TextureAtlasSprite[] sprites) {
        if (sprites == null) return "null";
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < sprites.length; i++) {
            if (i > 0) result.append(", ");
            result.append(i).append('=').append(describeSprite(sprites[i]));
        }
        return result.append(']').toString();
    }

    private static String describeSprite(TextureAtlasSprite sprite) {
        return sprite == null ? "<null>" : sprite.contents().name().toString();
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
                throw new IllegalArgumentException(
                        "Unsupported face: " + face
                );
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

        for (int i = 0; i < 4; i++) {
            vertices[i]
                    .positionf(
                            positions[i][0],
                            positions[i][1],
                            positions[i][2]
                    )
                    .texf(tex[i][0], tex[i][1])
                    .normalf(
                            face.getStepX(),
                            face.getStepY(),
                            face.getStepZ()
                    );
        }

        return quad;
    }

    private static MutableQuad[] createDoubleFace(
            Direction face,
            Vector3f center,
            Vector3f radius,
            UvFace uv
    ) {
        MutableQuad front = createFace(face, center, radius, uv);
        return new MutableQuad[] {
                front,
                front.copyAndInvertNormal()
        };
    }

    private static MutableQuad[] setupSideQuads(
            Direction side,
            float size,
            boolean isColour
    ) {
        boolean extended = size > 0.25F;
        MutableQuad[] quads = new MutableQuad[extended ? 16 : 8];

        Vector3f center = new Vector3f(
                0.5F + side.getStepX() * 0.375F,
                0.5F + side.getStepY() * 0.375F,
                0.5F + side.getStepZ() * 0.375F
        );

        Vector3f radius = new Vector3f(
                side.getAxis() == Direction.Axis.X ? 0.125F : 0.25F,
                side.getAxis() == Direction.Axis.Y ? 0.125F : 0.25F,
                side.getAxis() == Direction.Axis.Z ? 0.125F : 0.25F
        );

        int quadIndex = 0;

        for (Direction face : Direction.values()) {
            if (face.getAxis() == side.getAxis()) {
                continue;
            }

            UvFace uv = CONNECTED_UVS[
                    UV_TYPE_INDICES[face.ordinal()][side.ordinal()]
            ];

            MutableQuad quad = createFace(face, center, radius, uv);
            quad.setCalculatedDiffuse();

            if (isColour) {
                quad.translatef(
                        -face.getStepX() * COLOUR_OFFSET,
                        -face.getStepY() * COLOUR_OFFSET,
                        -face.getStepZ() * COLOUR_OFFSET
                );
            }

            quads[quadIndex++] = quad;
        }

        if (extended) {
            float extensionLength = size - 0.25F;

            radius = new Vector3f(
                    side.getAxis() == Direction.Axis.X
                            ? extensionLength / 2.0F : radius.x,
                    side.getAxis() == Direction.Axis.Y
                            ? extensionLength / 2.0F : radius.y,
                    side.getAxis() == Direction.Axis.Z
                            ? extensionLength / 2.0F : radius.z
            );

            center = new Vector3f(
                    0.5F + side.getStepX()
                            * (0.5F + extensionLength / 2.0F),
                    0.5F + side.getStepY()
                            * (0.5F + extensionLength / 2.0F),
                    0.5F + side.getStepZ()
                            * (0.5F + extensionLength / 2.0F)
            );

            UvFace[] extensionUvs = {
                    new UvFace(0.25F, 1.0F - extensionLength, 0.75F, 1.0F),
                    new UvFace(0.25F, 0.0F, 0.75F, extensionLength),
                    new UvFace(1.0F - extensionLength, 0.25F, 1.0F, 0.75F),
                    new UvFace(0.0F, 0.25F, extensionLength, 0.75F)
            };

            for (Direction face : Direction.values()) {
                if (face.getAxis() == side.getAxis()) {
                    continue;
                }

                UvFace uv = extensionUvs[
                        UV_TYPE_INDICES[face.ordinal()][side.ordinal()]
                ];

                MutableQuad quad = createFace(face, center, radius, uv);
                quad.setCalculatedDiffuse();

                if (isColour) {
                    quad.translatef(
                            -face.getStepX() * COLOUR_OFFSET,
                            -face.getStepY() * COLOUR_OFFSET,
                            -face.getStepZ() * COLOUR_OFFSET
                    );
                }

                quads[quadIndex++] = quad;
            }
        }

        if (isColour) {
            duplicateInverted(quads);
        } else {
            duplicateDarker(quads);
        }

        return quads;
    }

    private static void duplicateDarker(MutableQuad[] quads) {
        int halfLength = quads.length / 2;
        float multiplier = OPTION_INSIDE_COLOUR_MULT.getAsFloat();

        for (int i = 0; i < halfLength; i++) {
            MutableQuad from = quads[i];

            if (from != null) {
                MutableQuad to = from.copyAndInvertNormal();
                to.setCalculatedDiffuse();
                to.multColourd(multiplier);
                quads[i + halfLength] = to;
            }
        }
    }

    private static void duplicateInverted(MutableQuad[] quads) {
        int halfLength = quads.length / 2;

        for (int i = 0; i < halfLength; i++) {
            MutableQuad from = quads[i];

            if (from != null) {
                quads[i + halfLength] = from.copyAndInvertNormal();
            }
        }
    }

    @Override
    public List<BakedQuad> generateCutout(PipeBaseCutoutKey key) {
        PipeModelPipelineLog.logOnce(
                "block-cutout-generate:" + key.hashCode(),
                "BLOCK_CUTOUT_GENERATE_INPUT",
                "definition=" + (key.definition == null ? "null" : key.definition.identifier)
                        + "; center=" + PipeModelPipelineLog.describe(key.centerSprite)
                        + "; sides=" + java.util.Arrays.toString(key.sideSprites)
                        + "; connections=" + java.util.Arrays.toString(key.connections)
                        + "; colour=" + key.colour
                        + "; colourType=" + key.colourType);

        List<MutableQuad> quads = new ArrayList<>();

        TextureAtlasSprite[] spriteArray = getItemSprites(key.definition);
        TextureAtlasSprite borderSprite = getBorderSprite(key);

        int colour = borderSprite == null
                ? -1
                : getPipeModelColour(key.colour);

        int borderR = colour & 0xFF;
        int borderG = (colour >> 8) & 0xFF;
        int borderB = (colour >> 16) & 0xFF;

        for (Direction face : Direction.values()) {
            float size = key.connections[face.ordinal()];

            PipeFaceTex tex = size > 0 || key.centerSprite == null
                    ? key.sideSprites[face.ordinal()]
                    : key.centerSprite;

            MutableQuad[] quadArray = size == 0
                    ? QUADS[0][face.ordinal()]
                    : setupSideQuads(face, size, false);

            int startIndex = quads.size();

            for (int i = 0; i < tex.getCount(); i++) {
                int textureIndex = tex.getTexture(i);
                TextureAtlasSprite selectedSprite =
                        getSprite(spriteArray, tex, i);
                PipeModelPipelineLog.logOnce(
                        "block-face-texture:" + key.hashCode() + ":" + face + ":" + i,
                        "BLOCK_FACE_TEXTURE",
                        "face=" + face
                                + "; connectionSize=" + size
                                + "; faceTextureIndex=" + textureIndex
                                + "; texturePath=" + (key.definition != null
                                        && textureIndex >= 0
                                        && textureIndex < key.definition.textures.length
                                        ? key.definition.textures[textureIndex] : "<out-of-range>")
                                + "; sprite=" + describeSprite(selectedSprite));

                addQuads(
                        quadArray,
                        quads,
                        selectedSprite
                );

                int c = tex.getColour(i);
                int r = c & 0xFF;
                int g = (c >> 8) & 0xFF;
                int b = (c >> 16) & 0xFF;

                for (int q = startIndex; q < quads.size(); q++) {
                    quads.get(q).multColouri(r, g, b, 0xFF);
                }

                startIndex = quads.size();
            }

            if (borderSprite != null) {
                addQuads(quadArray, quads, borderSprite);

                for (int i = startIndex; i < quads.size(); i++) {
                    quads.get(i).multColouri(
                            borderR,
                            borderG,
                            borderB,
                            0xFF
                    );
                }
            }
        }

        List<BakedQuad> baked = new ArrayList<>(quads.size());

        for (MutableQuad quad : quads) {
            baked.add(quad.toBakedBlock());
        }

        PipeModelPipelineLog.logOnce(
                "block-cutout-generated:" + key.hashCode(),
                "BLOCK_CUTOUT_GENERATE_OUTPUT",
                "definition=" + (key.definition == null ? "null" : key.definition.identifier)
                        + "; mutableQuadCount=" + quads.size()
                        + "; bakedQuadCount=" + baked.size());
        return baked;
    }

    @Nullable
    private static TextureAtlasSprite getBorderSprite(PipeBaseCutoutKey key) {
        if (key.colour == null) {
            return null;
        }

        if (key.colourType == EnumPipeColourType.BORDER_INNER) {
            return PipeSprites.PIPE_COLOUR_BORDER_INNER.getSprite();
        }

        if (key.colourType == EnumPipeColourType.BORDER_OUTER) {
            return PipeSprites.PIPE_COLOUR_BORDER_OUTER.getSprite();
        }

        return null;
    }

    private static TextureAtlasSprite getSprite(
            TextureAtlasSprite[] array,
            PipeFaceTex tex,
            int spriteIndex
    ) {
        return getSprite(array, tex.getTexture(spriteIndex));
    }

    private static TextureAtlasSprite getSprite(
            TextureAtlasSprite[] array,
            int index
    ) {
        if (array == null || index < 0 || index >= array.length) {
            return SpriteUtil.missingSprite();
        }

        return array[index];
    }

    @Override
    public List<BakedQuad> generateTranslucent(PipeBaseTranslucentKey key) {
        PipeModelPipelineLog.logOnce(
                "block-translucent-generate:" + key.hashCode(),
                "BLOCK_TRANSLUCENT_GENERATE_INPUT",
                "colour=" + key.colour
                        + "; connections=" + java.util.Arrays.toString(key.connections)
                        + "; shouldRender=" + key.shouldRender());

        if (!key.shouldRender()) {
            return List.of();
        }

        List<MutableQuad> quads = new ArrayList<>();
        TextureAtlasSprite sprite =
                PipeSprites.PIPE_COLOUR.getSprite();

        for (Direction face : Direction.values()) {
            float size = key.connections[face.ordinal()];

            if (size > 0) {
                addQuads(
                        setupSideQuads(face, size, true),
                        quads,
                        sprite
                );
            } else {
                addQuads(
                        QUADS_COLOURED[0][face.ordinal()],
                        quads,
                        sprite
                );
            }
        }

        int colour = getPipeModelColour(key.colour);
        List<BakedQuad> baked = new ArrayList<>(quads.size());

        for (MutableQuad quad : quads) {
            quad.colouri(colour);
            baked.add(quad.toBakedBlock());
        }

        PipeModelPipelineLog.logOnce(
                "block-translucent-generated:" + key.hashCode(),
                "BLOCK_TRANSLUCENT_GENERATE_OUTPUT",
                "mutableQuadCount=" + quads.size()
                        + "; bakedQuadCount=" + baked.size()
                        + "; overlaySprite=" + describeSprite(sprite)
                        + "; colour=" + key.colour);
        return baked;
    }

    private static int getPipeModelColour(DyeColor colour) {
        int rgb = colour.getFireworkColor();
        return 0xFF000000 | swapRedBlue(rgb);
    }

    private static int swapRedBlue(int colour) {
        return (colour & 0xFF00FF00)
                | ((colour & 0x000000FF) << 16)
                | ((colour & 0x00FF0000) >>> 16);
    }

    private static void addQuads(
            MutableQuad[] from,
            List<MutableQuad> to,
            TextureAtlasSprite sprite
    ) {
        for (MutableQuad original : from) {
            if (original == null) {
                continue;
            }

            MutableQuad copy = new MutableQuad(original);
            copy.setSprite(sprite);
            copy.texFromSprite(sprite);
            to.add(copy);
        }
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

        static UvFace from16(
                int minU,
                int minV,
                int maxU,
                int maxV
        ) {
            return new UvFace(
                    minU / 16.0F,
                    minV / 16.0F,
                    maxU / 16.0F,
                    maxV / 16.0F
            );
        }
    }
}
