package dragonshoard.misc.pipes.client;

import javax.annotation.Nullable;

import dragonshoard.api.pipes.pluggable.PipePluggable;
import dragonshoard.misc.pipes.tile.TilePipeHolder;

import net.minecraft.client.color.block.BlockColor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public enum PipeBlockColours implements BlockColor {
    INSTANCE;

    @Override
    public int getColor(
            BlockState state,
            @Nullable BlockAndTintGetter world,
            @Nullable BlockPos pos,
            int tintIndex
    ) {
        if (world != null && pos != null) {
            BlockEntity tile = world.getBlockEntity(pos);

            if (tile instanceof TilePipeHolder tilePipeHolder) {
                Direction side = Direction.from3DDataValue(
                        tintIndex % Direction.values().length
                );

                PipePluggable pluggable =
                        tilePipeHolder.getPluggable(side);

                if (pluggable != null) {
                    return pluggable.getBlockColor(tintIndex / 6);
                }
            }
        }

        return -1;
    }
}