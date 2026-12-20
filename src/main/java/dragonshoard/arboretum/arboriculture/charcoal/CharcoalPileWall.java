
package dragonshoard.arboretum.arboriculture.charcoal;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.arboriculture.ICharcoalPileWall;

import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class CharcoalPileWall implements ICharcoalPileWall {

    @Nullable
    private final BlockState blockState;

    @Nullable
    private final Block block;

    private final int charcoalAmount;

    public CharcoalPileWall(BlockState blockState, int charcoalAmount) {
        this.blockState = Preconditions.checkNotNull(blockState);
        this.block = null;
        this.charcoalAmount = charcoalAmount;
    }

    public CharcoalPileWall(Block block, int charcoalAmount) {
        this.blockState = null;
        this.block = Preconditions.checkNotNull(block);
        this.charcoalAmount = charcoalAmount;
    }

    @Override
    public int getCharcoalAmount() {
        return charcoalAmount;
    }

    @Override
    public boolean matches(BlockState state) {
        return block == state.getBlock()
            || (blockState != null && blockState.equals(state));
    }

    @Override
    public NonNullList<ItemStack> getDisplayItems() {
        if (blockState != null) {
            return NonNullList.withSize(1, new ItemStack(blockState.getBlock()));
        }

        if (block != null) {
            return NonNullList.withSize(1, new ItemStack(block));
        }

        return NonNullList.create();
    }
}
