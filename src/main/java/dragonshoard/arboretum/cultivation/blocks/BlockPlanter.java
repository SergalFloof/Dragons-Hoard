
package dragonshoard.arboretum.cultivation.blocks;

import java.util.List;

import dragonshoard.arboretum.core.blocks.BlockBase;
import dragonshoard.arboretum.core.render.ParticleRender;
import dragonshoard.arboretum.cultivation.tiles.TilePlanter;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.loot.LootParams;

public class BlockPlanter extends BlockBase<BlockTypePlanter> {

    public static final BooleanProperty MANUAL =
            BooleanProperty.create("manual");

    public BlockPlanter(BlockTypePlanter blockType) {
        super(
                blockType,
                BlockBehaviour.Properties.of()
                        .strength(2.0F)
                        .mapColor(net.minecraft.world.level.material.MapColor.WOOD)
        );

        registerDefaultState(
                stateDefinition.any()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(MANUAL, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(
            StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(MANUAL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        BlockEntity blockEntity = super.newBlockEntity(pos, state);

        if (blockEntity instanceof TilePlanter planter) {
            planter.setManual(state.getValue(MANUAL));
        }

        return blockEntity;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(MANUAL, isManual(context.getItemInHand()));
    }

    @Override
    public List<ItemStack> getDrops(
            BlockState state,
            LootParams.Builder lootParams) {

        return List.of(get(state.getValue(MANUAL)));
    }

    public static boolean isManual(ItemStack stack) {
        return stack.getTagElement("Forestry") != null
                && stack.getTagElement("Forestry").getBoolean("Manual");
    }

    public ItemStack get(boolean manual) {
        ItemStack stack = new ItemStack(this);

        if (manual) {
            stack.getOrCreateTagElement("Forestry")
                    .putBoolean("Manual", true);
        }

        return stack;
    }
}
