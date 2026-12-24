package dragonshoard.api.core;

import net.minecraft.core.BlockPos;

public interface IBox extends IZone {

    IBox expand(int amount);

    IBox contract(int amount);

    BlockPos min();

    BlockPos max();

    default BlockPos size() {
        return max().subtract(min()).offset(1, 1, 1);
    }
}