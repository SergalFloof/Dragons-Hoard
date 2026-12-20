
package dragonshoard.arboretum.farming.logic.crops;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.ICrop;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class Crop implements ICrop {

    private final Level level;
    protected final BlockPos position;

    protected Crop(Level level, BlockPos position) {
        this.level = level;
        this.position = position;
    }

    protected abstract boolean isCrop(Level level, BlockPos pos);

    protected abstract NonNullList<ItemStack> harvestBlock(
            Level level,
            BlockPos pos
    );

    @Nullable
    @Override
    public NonNullList<ItemStack> harvest() {
        if (!isCrop(level, position)) {
            return null;
        }

        return harvestBlock(level, position);
    }

    @Override
    public BlockPos getPosition() {
        return position;
    }
}
