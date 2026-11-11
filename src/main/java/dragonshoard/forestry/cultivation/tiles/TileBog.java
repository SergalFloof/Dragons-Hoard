
package dragonshoard.forestry.cultivation.tiles;

import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.farming.logic.ForestryFarmIdentifier;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class TileBog extends TilePlanter {

    public TileBog(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, ForestryFarmIdentifier.PEAT);
    }

    @Override
    public NonNullList<ItemStack> createGermlingStacks() {
        return NonNullList.create();
    }

    @Override
    public NonNullList<ItemStack> createResourceStacks() {
        return createList(
                new ItemStack(ModuleCore.getBlocks().bogEarth),
                new ItemStack(ModuleCore.getBlocks().bogEarth),
                new ItemStack(ModuleCore.getBlocks().bogEarth),
                new ItemStack(ModuleCore.getBlocks().bogEarth)
        );
    }

    @Override
    public NonNullList<ItemStack> createProductionStacks() {
        return createList(
                new ItemStack(ModuleCore.getItems().peat),
                new ItemStack(ModuleCore.getItems().peat),
                new ItemStack(ModuleCore.getItems().peat),
                new ItemStack(ModuleCore.getItems().peat)
        );
    }
}
