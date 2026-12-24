package dragonshoard.api.tiles;

import dragonshoard.api.core.IAreaProvider;
import net.minecraft.core.BlockPos;

public interface ITileAreaProvider extends IAreaProvider {

    boolean isValidFromLocation(BlockPos blockPos);
}