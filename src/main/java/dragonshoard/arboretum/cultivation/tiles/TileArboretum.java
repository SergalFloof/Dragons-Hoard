
package dragonshoard.arboretum.cultivation.tiles;

import dragonshoard.arboretum.farming.logic.ForestryFarmIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class TileArboretum extends TilePlanter {

    public TileArboretum(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, ForestryFarmIdentifier.ARBOREAL);
    }

    @Override
    public NonNullList<ItemStack> createGermlingStacks() {
        return createList(
                new ItemStack(Blocks.OAK_SAPLING),
                new ItemStack(Blocks.BIRCH_SAPLING),
                new ItemStack(Blocks.BIRCH_SAPLING),
                new ItemStack(Blocks.OAK_SAPLING)
        );
    }

    @Override
    public NonNullList<ItemStack> createResourceStacks() {
        return createList(
                new ItemStack(Blocks.DIRT),
                new ItemStack(Blocks.DIRT),
                new ItemStack(Blocks.DIRT),
                new ItemStack(Blocks.DIRT)
        );
    }

    @Override
    public NonNullList<ItemStack> createProductionStacks() {
        return createList(
                new ItemStack(Blocks.OAK_LOG),
                new ItemStack(Items.APPLE),
                new ItemStack(Items.APPLE),
                new ItemStack(Blocks.OAK_LOG)
        );
    }
}
