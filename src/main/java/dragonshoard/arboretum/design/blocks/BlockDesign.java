
package dragonshoard.arboretum.design.blocks;

import java.util.List;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.ISpriteRegister;
import dragonshoard.arboretum.api.core.IStateMapperRegister;
import dragonshoard.arboretum.api.core.ITextureManager;
import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.design.IToolHammer;
import dragonshoard.arboretum.core.blocks.BlockMetadata;
import dragonshoard.arboretum.core.blocks.TileEntityMetadata;
import dragonshoard.arboretum.core.debug.ModelPathDiagnostics;
import dragonshoard.arboretum.core.models.ModelManager;
import dragonshoard.arboretum.core.models.baker.ModelMutlipass;
import dragonshoard.arboretum.design.Design;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.core.client.model.BlockModelEntry;
import dragonshoard.core.client.model.IMultipassBlock;
import dragonshoard.core.client.render.IColoredBlock;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.model.data.ModelData;

public abstract class BlockDesign extends BlockMetadata
        implements IMultipassBlock<BlockDesign.Key>,
        IColoredBlock,
        ISpriteRegister,
        IStateMapperRegister {

    public static final Direction[] RENDER_DIRECTIONS = {
            Direction.DOWN,
            Direction.UP,
            Direction.EAST,
            Direction.WEST,
            Direction.NORTH,
            Direction.SOUTH
    };

    public static final Direction[] RENDER_DIRECTIONS_ITEM = {
            Direction.DOWN,
            Direction.UP,
            Direction.WEST,
            Direction.EAST,
            Direction.SOUTH,
            Direction.NORTH
    };

    private final IDesignSystem designSystem;

    public BlockDesign(
            final IDesignSystem system,
            final BlockBehaviour.Properties properties
    ) {
        super(properties);
        this.designSystem = system;
    }

    @Override
    public InteractionResult use(
            final BlockState state,
            final Level level,
            final BlockPos pos,
            final Player player,
            final InteractionHand hand,
            final BlockHitResult hit
    ) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        final ItemStack item = player.getItemInHand(hand);

        if (item.isEmpty()
                || !(item.getItem() instanceof IToolHammer hammer)
                || !hammer.isActive(item)) {
            return InteractionResult.PASS;
        }

        final TileEntityMetadata tile =
                TileEntityMetadata.getTile(level, pos);

        if (tile == null) {
            return InteractionResult.PASS;
        }

        final DesignBlock designBlock =
                getCarpentryBlock(level, pos);

        designBlock.rotate(
                hit.getDirection(),
                item,
                player,
                level,
                pos
        );

        tile.setTileMetadata(
                designBlock.getBlockMetadata(this.designSystem),
                true
        );

        return InteractionResult.SUCCESS;
    }

    public abstract ItemStack getCreativeStack(IDesign design);

    public IDesignSystem getDesignSystem() {
        return this.designSystem;
    }

    @Override
    public String getDisplayName(final ItemStack itemStack) {
        final DesignBlock block = DesignHelper.getDesignBlock(
                this.designSystem,
                TileEntityMetadata.getItemDamage(itemStack)
        );

        return getBlockName(block);
    }

    public abstract String getBlockName(DesignBlock block);

    public DesignBlock getCarpentryBlock(
            final BlockGetter world,
            final BlockPos pos
    ) {
        return DesignHelper.getDesignBlock(
                this.designSystem,
                TileEntityMetadata.getTileMetadata(world, pos)
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            final BlockState state,
            @Nullable final BlockAndTintGetter world,
            @Nullable final BlockPos pos,
            final int tintIndex
    ) {
        if (world == null || pos == null) {
            return 0xFFFFFF;
        }

        final DesignBlock block = getCarpentryBlock(world, pos);

        return tintIndex > 0
                ? block.getSecondaryColour()
                : block.getPrimaryColour();
    }

    public int primaryColor(final int damage) {
        final DesignBlock block =
                DesignHelper.getDesignBlock(this.designSystem, damage);

        return block.getPrimaryColour();
    }

    public int secondaryColor(final int damage) {
        final DesignBlock block =
                DesignHelper.getDesignBlock(this.designSystem, damage);

        return block.getSecondaryColour();
    }

    public ItemStack getItemStack(
            final int plank1,
            final int plank2,
            final int design
    ) {
        return TileEntityMetadata.getItemStack(
                this,
                DesignHelper.getMetadata(
                        plank1,
                        plank2,
                        design,
                        0,
                        Direction.UP.ordinal()
                )
        );
    }

    @Override
    public int getDroppedMeta(
            final BlockState state,
            final int tileMetadata
    ) {
        final DesignBlock block =
                DesignHelper.getDesignBlock(this.designSystem, tileMetadata);

        return block.getItemMetadata(this.designSystem);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getRenderPasses() {
        return 2;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public Key getInventoryKey(final ItemStack stack) {
        return new Key(
                TileEntityMetadata.getItemDamage(stack),
                true
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public Key getWorldKey(
            final BlockState state,
            final ModelData extraData
    ) {
        final Integer metadata =
                extraData.get(TileEntityMetadata.DESIGN_METADATA);

        return new Key(
                metadata == null ? 0 : metadata,
                false
        );
    }


@Override
@OnlyIn(Dist.CLIENT)
public TextureAtlasSprite getSprite(
        @Nullable final Key key,
        @Nullable final Direction facing,
        final int pass
) {
	ModelPathDiagnostics.logMessage(
	        "BLOCK DESIGN GET SPRITE ENTERED"
	        + " | BLOCK: " + BuiltInRegistries.BLOCK.getKey(this)
	        + " | FACE: " + facing
	        + " | PASS: " + pass
	);
    final int metadata = key == null ? 0 : key.metadata;
    final boolean inventory = key != null && key.item;

    final Direction[] renderDirections = inventory
            ? RENDER_DIRECTIONS_ITEM
            : RENDER_DIRECTIONS;

    final DesignBlock block =
            DesignHelper.getDesignBlock(this.designSystem, metadata);

    final Direction renderFacing = facing == null
            ? renderDirections[0]
            : renderDirections[facing.ordinal()];

    final TextureAtlasSprite sprite;

    if (facing == null || pass <= 0) {
        sprite = block.getPrimarySprite(
                this.designSystem,
                renderFacing
        );
    } else {
        sprite = block.getSecondarySprite(
                this.designSystem,
                renderFacing
        );
    }

    final String spriteName = sprite == null
            ? "NULL"
            : sprite.contents().name().toString();

    ModelPathDiagnostics.logMessage(
            "DESIGN SPRITE SELECTION"
            + " | BLOCK: " + BuiltInRegistries.BLOCK.getKey(this)
            + " | METADATA: " + metadata
            + " | MODEL: " + (inventory ? "ITEM" : "WORLD")
            + " | DESIGN: " + block.getDesign().getName()
            + " | PASS: " + pass
            + " | LAYER: " + (pass > 0 ? "SECONDARY" : "PRIMARY")
            + " | FACE: " + (facing == null ? "PARTICLE" : facing)
            + " | RENDER FACE: " + renderFacing
            + " | SPRITE: " + spriteName
    );

    return sprite;
}


    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        final ResourceLocation registryName =
                BuiltInRegistries.BLOCK.getKey(this);

        ItemBlockRenderTypes.setRenderLayer(
                this,
                RenderType.cutoutMipped()
        );

        final ModelResourceLocation itemLocation =
                new ModelResourceLocation(registryName, "inventory");
        
        ModelPathDiagnostics.logMessage(
                "CUSTOM MODEL REGISTRATION REQUESTED: " + registryName
        );

        ModelPathDiagnostics.logMessage(
                "CUSTOM MODEL ITEM LOCATION: " + itemLocation
        );

        ModelManager.registerCustomBlockModel(
                new BlockModelEntry(
                        registryName,
                        itemLocation,
                        new ModelMutlipass<>(BlockDesign.class),
                        this
                )
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(final ITextureManager manager) {
        for (IDesignSystem system :
                Design.getDesignManager().getDesignSystems()) {
            system.registerSprites();
        }
    }

    public static class Key {

        private final int metadata;
        private final boolean item;

        public Key(final int metadata, final boolean item) {
            this.metadata = metadata;
            this.item = item;
        }

        @Override
        public boolean equals(final Object obj) {
            if (this == obj) {
                return true;
            }

            if (!(obj instanceof Key key)) {
                return false;
            }

            return key.item == this.item
                    && key.metadata == this.metadata;
        }

        @Override
        public int hashCode() {
            return 31 * (31 + this.metadata)
                    + Boolean.hashCode(this.item);
        }
    }

    /**
     * Builds the material information used by the block's item tooltip.
     * Call this from the associated BlockItem's appendHoverText method.
     */
    public void addDesignTooltip(
            final ItemStack stack,
            final List<Component> tooltip
    ) {
        final DesignBlock block = DesignHelper.getDesignBlock(
                this.designSystem,
                TileEntityMetadata.getItemDamage(stack)
        );

        final String materialName;

        if (block.getPrimaryMaterial() != block.getSecondaryMaterial()) {
            materialName =
                    block.getPrimaryMaterial().getDesignMaterialName()
                    + " and "
                    + block.getSecondaryMaterial().getDesignMaterialName();
        } else {
            materialName =
                    block.getPrimaryMaterial().getDesignMaterialName();
        }

        tooltip.add(Component.literal(materialName));
    }
}
