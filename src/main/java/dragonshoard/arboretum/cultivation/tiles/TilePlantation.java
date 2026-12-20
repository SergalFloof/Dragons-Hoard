
package dragonshoard.arboretum.cultivation.tiles;

import dragonshoard.arboretum.farming.logic.ForestryFarmIdentifier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TilePlantation extends TilePlanter {

    public TilePlantation(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, ForestryFarmIdentifier.RUBBER);
    }

    @Override
    public NonNullList<ItemStack> createGermlingStacks() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> createResourceStacks() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> createProductionStacks() {
        return NonNullList.create();
    }
}
