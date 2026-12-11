
package dragonshoard.forestry.botany.blocks;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.api.core.ISpriteRegister;
import dragonshoard.forestry.api.core.IStateMapperRegister;
import dragonshoard.forestry.api.core.ITextureManager;
import dragonshoard.forestry.core.blocks.IMultipassBlock;
import dragonshoard.forestry.core.blocks.IColoredBlock;
import dragonshoard.forestry.core.models.BlockModelEntry;
import dragonshoard.forestry.core.models.ModelManager;
import dragonshoard.forestry.core.models.baker.ModelMutlipass;
import dragonshoard.forestry.api.core.IModelBaker;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.model.data.ModelData;
import dragonshoard.forestry.botany.ceramic.brick.CeramicBrickPair;
import dragonshoard.forestry.botany.ceramic.brick.CeramicBrickType;
import dragonshoard.forestry.botany.tile.TileCeramicBrick;
import dragonshoard.forestry.registration.BlockEntityRegistration;
import dragonshoard.forestry.core.config.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class BlockCeramicBrick extends Block implements EntityBlock, IItemModelRegister, IMultipassBlock<CeramicBrickPair>, ISpriteRegister, IStateMapperRegister, IColoredBlock {

    public static final EnumProperty<CeramicBrickType> TYPE =
            EnumProperty.create("type", CeramicBrickType.class);

    public BlockCeramicBrick() {
        super(BlockBehaviour.Properties.of()
                .mapColor(MapColor.STONE)
                .strength(1.0F, 5.0F)
                .noOcclusion());

        registerDefaultState(
                stateDefinition.any().setValue(TYPE, CeramicBrickType.TILE)
        );
    }

    @Override
    @Nullable
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileCeramicBrick(
                BlockEntityRegistration.TILE_CERAMIC_BRICK.get(),
                pos,
                state
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<Block, BlockState> builder
    ) {
        builder.add(TYPE);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        ItemStack stack = context.getItemInHand();
        CeramicBrickPair pair = new CeramicBrickPair(stack);

        return defaultBlockState().setValue(TYPE, pair.getType());
    }

    

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable net.minecraft.world.entity.LivingEntity placer,
            ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);

        if (level.getBlockEntity(pos) instanceof TileCeramicBrick ceramic) {
            CeramicBrickPair pair = new CeramicBrickPair(stack);
            ceramic.setColors(pair.getColorFirst(), pair.getColorSecond());
        }
    }

    @Override
    public void playerWillDestroy(
            Level level,
            BlockPos pos,
            BlockState state,
            Player player
    ) {
        if (!level.isClientSide && !player.isCreative()) {
            if (level.getBlockEntity(pos) instanceof TileCeramicBrick ceramic) {
                popResource(level, pos, ceramic.getStack(1));
            }
        }

        super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockGetter level,
            BlockPos pos,
            BlockState state
    ) {
        if (level.getBlockEntity(pos) instanceof TileCeramicBrick ceramic) {
            return ceramic.pair().getStack(1);
        }

        return super.getCloneItemStack(level, pos, state);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void appendHoverText(
            ItemStack stack,
            @Nullable BlockGetter level,
            List<Component> tooltip,
            net.minecraft.world.item.TooltipFlag flag
    ) {
        super.appendHoverText(stack, level, tooltip, flag);

        CeramicBrickPair pair = new CeramicBrickPair(stack);
        tooltip.add(Component.literal(pair.getName()));
    }

    public void addCreativeItems(NonNullList<ItemStack> items) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            items.add(new CeramicBrickPair(
                    color,
                    color,
                    CeramicBrickType.TILE
            ).getStack(1));
        }

        for (CeramicBrickType type : CeramicBrickType.VALUES) {
            if (type.canDouble()) {
                items.add(new CeramicBrickPair(
                        EnumFlowerColor.Brown,
                        EnumFlowerColor.Gold,
                        type
                ).getStack(1));
            }
        }

        items.add(new CeramicBrickPair(
                EnumFlowerColor.Gold,
                EnumFlowerColor.Gold,
                CeramicBrickType.SPLIT
        ).getStack(1));

        items.add(new CeramicBrickPair(
                EnumFlowerColor.Brown,
                EnumFlowerColor.Brown,
                CeramicBrickType.CHEQUERED
        ).getStack(1));

        items.add(new CeramicBrickPair(
                EnumFlowerColor.Gold,
                EnumFlowerColor.Brown,
                CeramicBrickType.LARGE_BRICK
        ).getStack(1));
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int getRenderPasses() {
        return 3;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public CeramicBrickPair getInventoryKey(ItemStack stack) {
        return new CeramicBrickPair(stack);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public CeramicBrickPair getWorldKey(BlockState state, ModelData extraData) {
        Integer pairId = extraData.get(TileCeramicBrick.CERAMIC_PAIR);
        if (pairId != null) {
            return new CeramicBrickPair(pairId);
        }

        return new CeramicBrickPair(
                EnumFlowerColor.DarkSeaGreen,
                EnumFlowerColor.DarkSeaGreen,
                state.getValue(TYPE)
        );
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public TextureAtlasSprite getSprite(
            @Nullable CeramicBrickPair pair,
            @Nullable Direction facing,
            int pass
    ) {
        CeramicBrickType type = pair == null
                ? CeramicBrickType.TILE
                : pair.getType();
        TextureAtlasSprite[] sprites = type.getSprites();

        if (sprites == null || pass >= sprites.length) {
            return net.minecraft.client.Minecraft.getInstance()
                    .getTextureAtlas(net.minecraft.world.inventory.InventoryMenu.BLOCK_ATLAS)
                    .apply(net.minecraft.client.renderer.texture.MissingTextureAtlasSprite.getLocation());
        }

        return sprites[Math.max(0, pass)];
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerSprites(ITextureManager manager) {
        // Ceramic brick sprites are collected by the block atlas and resolved
        // after stitching in CeramicBrickType.
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void registerStateMapper() {
        ResourceLocation registryName = BuiltInRegistries.BLOCK.getKey(this);
        ModelResourceLocation itemLocation =
                new ModelResourceLocation(registryName, "inventory");

        ModelManager.registerCustomBlockModel(
                new BlockModelEntry(
                        registryName,
                        itemLocation,
                        new ModelMutlipass<>(BlockCeramicBrick.class),
                        this
                )
        );
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
    	manager.registerItemModel(
    	        item,
    	        0,
    	        Constants.ASSETS,
    	        "ceramic_brick"
    	);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public int colorMultiplier(
            BlockState state,
            @Nullable net.minecraft.world.level.BlockAndTintGetter level,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        if (level != null && pos != null
                && level.getBlockEntity(pos) instanceof TileCeramicBrick ceramic) {
            if (tintIndex == 1) {
                return ceramic.getColorFirst().getFlowerColorAllele().getColor(false);
            }
            if (tintIndex == 2) {
                return ceramic.getColorSecond().getFlowerColorAllele().getColor(false);
            }
        }
        return 0xFFFFFF;
    }
}
