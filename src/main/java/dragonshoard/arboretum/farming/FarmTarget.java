
package dragonshoard.arboretum.farming;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmHousing;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class FarmTarget {

    private final BlockPos start;
    private final FarmDirection direction;
    private final int limit;

    private int yOffset;
    private int extent;

    public FarmTarget(BlockPos start, FarmDirection direction, int limit) {
        this.start = start;
        this.direction = direction;
        this.limit = limit;
    }

    public BlockPos getStart() {
        return start;
    }

    public int getYOffset() {
        return yOffset;
    }

    public int getExtent() {
        return extent;
    }

    public FarmDirection getDirection() {
        return direction;
    }

    public void setExtentAndYOffset(
            Level level,
            @Nullable BlockPos platformPosition,
            IFarmHousing housing) {

        if (platformPosition == null) {
            extent = 0;
            return;
        }

        BlockPos.MutableBlockPos position = platformPosition.mutable();

        for (extent = 0; extent < limit; extent++) {
            if (!level.hasChunkAt(position)) {
                break;
            }

            if (!housing.isValidPlatform(level, position)) {
                break;
            }

            position.move(direction.getFacing());
        }

        yOffset = platformPosition.getY() + 1 - start.getY();
    }
}
