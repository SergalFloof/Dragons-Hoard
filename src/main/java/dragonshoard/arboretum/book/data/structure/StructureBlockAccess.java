package dragonshoard.arboretum.book.data.structure;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class StructureBlockAccess {

    private final StructureInfo data;
    private final BlockState[][][] structure;

    public StructureBlockAccess(StructureInfo data) {
        this.data = data;
        this.structure = data.data;
    }

    public BlockState getBlockState(BlockPos pos) {
        int x = pos.getX();
        int y = pos.getY();
        int z = pos.getZ();

        if (y >= 0 && y < structure.length) {
            if (x >= 0 && x < structure[y].length) {
                if (z >= 0 && z < structure[y][x].length) {
                    int index = y * (data.structureLength * data.structureWidth)
                            + x * data.structureWidth
                            + z;

                    if (index <= data.getLimiter()) {
                        BlockState state = structure[y][x][z];
                        return state != null ? state : Blocks.AIR.defaultBlockState();
                    }
                }
            }
        }

        return Blocks.AIR.defaultBlockState();
    }

    public boolean isAirBlock(BlockPos pos) {
        return getBlockState(pos).isAir();
    }
}