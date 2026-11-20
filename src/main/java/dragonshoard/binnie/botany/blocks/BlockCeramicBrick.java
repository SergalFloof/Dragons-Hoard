
package dragonshoard.binnie.botany.blocks;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.botany.ceramic.brick.CeramicBrickPair;
import dragonshoard.binnie.botany.ceramic.brick.CeramicBrickType;
import dragonshoard.binnie.botany.items.ItemCeramicBrick;
import dragonshoard.binnie.botany.tile.TileCeramicBrick;
import dragonshoard.binnie.core.Constants;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class BlockCeramicBrick extends Block implements IItemModelRegister {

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
    public void registerModel(Item item, IModelManager manager) {
        manager.registerItemModel(item, 0);
    }

    @OnlyIn(Dist.CLIENT)
    public int getTintColor(
            BlockState state,
            @Nullable BlockGetter level,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        if (level != null && pos != null
                && level.getBlockEntity(pos) instanceof TileCeramicBrick ceramic) {

            if (tintIndex == 1) {
                return ceramic.getColorFirst()
                        .getFlowerColorAllele().getColor(false);
            }

            if (tintIndex == 2) {
                return ceramic.getColorSecond()
                        .getFlowerColorAllele().getColor(false);
            }
        }

        return 0xFFFFFF;
    }
}
