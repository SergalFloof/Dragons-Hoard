package dragonshoard.forestry.farming.models;

import java.util.Objects;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;

import dragonshoard.forestry.core.models.DefaultTextureGetter;
import dragonshoard.forestry.core.models.ModelBlockCached;
import dragonshoard.forestry.farming.blocks.BlockFarm;
import dragonshoard.forestry.farming.blocks.EnumFarmBlockType;
import dragonshoard.forestry.farming.tiles.TileFarm;

@OnlyIn(Dist.CLIENT)
public class ModelFarmBlock
        extends ModelBlockCached<BlockFarm, ModelFarmBlock.Key> {

    private static final ModelProperty<Key> FARM_BLOCK_KEY =
            new ModelProperty<>();

    private static final ResourceLocation FARM_TEXTURE_DIRECTORY =
            new ResourceLocation("forestry", "block/farm");

    public static class Key {
        public final EnumFarmBlockTexture texture;
        public final EnumFarmBlockType type;

        private final int hashCode;

        public Key(EnumFarmBlockTexture texture, EnumFarmBlockType type) {
            this.texture = texture;
            this.type = type;
            this.hashCode = Objects.hash(texture, type);
        }

        @Override
        public boolean equals(Object other) {
            if (this == other) {
                return true;
            }

            if (!(other instanceof Key)) {
                return false;
            }

            Key otherKey = (Key) other;

            return otherKey.texture == texture
                    && otherKey.type == type;
        }

        @Override
        public int hashCode() {
            return hashCode;
        }
    }

    public ModelFarmBlock() {
        super(BlockFarm.class);
    }

    /**
     * The item model is a custom baked model. Report it as 3D before its
     * first inventory variant has been resolved, otherwise the item renderer
     * can treat the farm component like a flat generated sprite.
     */
    @Override
    public boolean isGui3d() {
        return true;
    }

    @Override
    public ModelData getModelData(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            ModelData modelData) {

        // BlockAndTintGetter is commonly a render-region view, not a Level.
        // TileUtil.getTile only handles Level, so read the block entity from
        // the render view directly to obtain the placed farm material.
        net.minecraft.world.level.block.entity.BlockEntity blockEntity =
                level.getBlockEntity(pos);
        TileFarm farm = blockEntity instanceof TileFarm tileFarm
                ? tileFarm
                : null;

        EnumFarmBlockTexture texture = farm != null
                ? farm.getFarmBlockTexture()
                : EnumFarmBlockTexture.BRICK_STONE;

        EnumFarmBlockType type = state.getValue(BlockFarm.META);

        Key key = new Key(texture, type);

        return ModelData.builder()
                .with(FARM_BLOCK_KEY, key)
                .build();
    }

    @Override
    protected Key getInventoryKey(ItemStack stack) {
        EnumFarmBlockTexture texture =
                EnumFarmBlockTexture.getFromCompound(stack.getTag());

        EnumFarmBlockType type =
                BlockFarm.getTypeFromIndex(stack.getDamageValue());

        return new Key(texture, type);
    }

    @Override
    protected Key getWorldKey(BlockState state, ModelData extraData) {
        Key key = extraData.get(FARM_BLOCK_KEY);

        if (key != null) {
            return key;
        }

        return new Key(
                EnumFarmBlockTexture.BRICK_STONE,
                state.getValue(BlockFarm.META)
        );
    }

    @Override
    protected void bakeBlock(
            BlockFarm blockFarm,
            ModelData extraData,
            Key key,
            dragonshoard.forestry.core.models.baker.ModelBaker baker,
            boolean inventory) {

        TextureAtlasSprite[] textures = getBaseSprites(key.texture);
        TextureAtlasSprite[] overlays = getOverlaySprites(key.type);

        // Diagnostic: render only the base material without FaceBakery
        // shading to determine whether side-face darkness is a lighting issue.
        // Restore addBlockModel(null, textures, -1) after the test.
        baker.addBlockModelUnshaded(textures, -1);

        // The overlay textures already contain the complete transparent
        // frame artwork. Render them as a second full-cube texture layer,
        // matching Forestry's original farm model implementation.
        baker.addBlockModelLayer(overlays, 0, 0.1F);

        // Use the base texture for the particle effect.
        baker.setParticleSprite(textures[0]);
    }

    /**
     * Resolves the original farm material textures directly from the block
     * atlas. Some vanilla baked models do not expose their face sprites
     * reliably through getQuads, so deriving these textures from baked
     * geometry can leave the farm's base layer black.
     */
    private static TextureAtlasSprite[] getBaseSprites(
            EnumFarmBlockTexture texture) {

        TextureAtlasSprite[] sprites =
                new TextureAtlasSprite[Direction.values().length];

        ResourceLocation top;
        ResourceLocation bottom;
        ResourceLocation side;

        switch (texture) {
            case BRICK_STONE -> {
                top = texture("stone_bricks");
                bottom = top;
                side = top;
            }
            case BRICK_MOSSY -> {
                top = texture("mossy_stone_bricks");
                bottom = top;
                side = top;
            }
            case BRICK_CRACKED -> {
                top = texture("cracked_stone_bricks");
                bottom = top;
                side = top;
            }
            case BRICK -> {
                top = texture("bricks");
                bottom = top;
                side = top;
            }
            case SANDSTONE_SMOOTH -> {
                top = texture("sandstone_top");
                bottom = texture("sandstone_bottom");
                side = texture("sandstone");
            }
            case SANDSTONE_CHISELED -> {
                top = texture("sandstone_top");
                bottom = texture("sandstone_bottom");
                side = texture("chiseled_sandstone");
            }
            case BRICK_NETHER -> {
                top = texture("nether_bricks");
                bottom = top;
                side = top;
            }
            case BRICK_CHISELED -> {
                top = texture("chiseled_stone_bricks");
                bottom = top;
                side = top;
            }
            case QUARTZ -> {
                top = texture("quartz_block_top");
                bottom = texture("quartz_block_bottom");
                side = texture("quartz_block_side");
            }
            case QUARTZ_CHISELED -> {
                top = texture("chiseled_quartz_block_top");
                bottom = top;
                side = texture("chiseled_quartz_block");
            }
            case QUARTZ_LINES -> {
                top = texture("quartz_pillar_top");
                bottom = top;
                side = texture("quartz_pillar");
            }
            default -> throw new IllegalStateException(
                    "Unhandled farm material texture: " + texture);
        }

        for (Direction direction : Direction.values()) {
            ResourceLocation location = switch (direction) {
                case UP -> top;
                case DOWN -> bottom;
                default -> side;
            };
            sprites[direction.ordinal()] =
                    DefaultTextureGetter.INSTANCE.apply(location);
        }

        return sprites;
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation("minecraft", "block/" + name);
    }

    /**
     * Matches the original Forestry face layout. Only the plain component
     * has dedicated top and reverse faces; the other component overlays use
     * their own sprite on every face.
     */
    private static TextureAtlasSprite[] getOverlaySprites(
            EnumFarmBlockType type) {

        TextureAtlasSprite[] sprites =
                new TextureAtlasSprite[Direction.values().length];

        String sideTexture = switch (type) {
            case PLAIN -> "plain";
            case BAND -> "band";
            case GEARBOX -> "gears";
            case HATCH -> "hatch";
            case VALVE -> "valve";
            case CONTROL -> "control";
        };

        for (Direction direction : Direction.values()) {
            String textureName;

            if (type == EnumFarmBlockType.PLAIN) {
                textureName = switch (direction) {
                    case DOWN, UP -> "top";
                    case NORTH -> "reverse";
                    default -> "plain";
                };
            } else {
                textureName = sideTexture;
            }

            ResourceLocation location = new ResourceLocation(
                    FARM_TEXTURE_DIRECTORY.getNamespace(),
                    FARM_TEXTURE_DIRECTORY.getPath()
                            + "/"
                            + textureName
            );

            sprites[direction.ordinal()] =
                    DefaultTextureGetter.INSTANCE.apply(location);
        }

        return sprites;
    }
}
