
package dragonshoard.forestry.core.utils;

import java.util.Comparator;

import net.minecraft.core.BlockPos;

public class TopDownBlockPosComparator implements Comparator<BlockPos> {

    public static final TopDownBlockPosComparator INSTANCE =
            new TopDownBlockPosComparator();

    private TopDownBlockPosComparator() {
    }

    @Override
    public int compare(BlockPos first, BlockPos second) {
        return Integer.compare(second.getY(), first.getY());
    }
}
