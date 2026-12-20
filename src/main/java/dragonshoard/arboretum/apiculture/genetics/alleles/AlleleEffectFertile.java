
package dragonshoard.arboretum.apiculture.genetics.alleles;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class AlleleEffectFertile extends AlleleEffectThrottled {

    private static final int MAX_BLOCK_FIND_TRIES = 5;

    public AlleleEffectFertile() {
        super("fertile", false, 6, true, false);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        BlockPos housingPos = housing.getCoordinates();
        Vec3i area = getModifiedArea(genome, housing);

        int blockX = getRandomOffset(
                level.getRandom(),
                housingPos.getX(),
                area.getX()
        );
        int blockZ = getRandomOffset(
                level.getRandom(),
                housingPos.getZ(),
                area.getZ()
        );

        int blockMaxY = housingPos.getY() + area.getY() / 2 + 1;
        int blockMinY = housingPos.getY() - area.getY() / 2 - 1;

        for (int attempt = 0; attempt < MAX_BLOCK_FIND_TRIES; attempt++) {
            if (tryTickColumn(
                    level,
                    blockX,
                    blockZ,
                    blockMaxY,
                    blockMinY
            )) {
                break;
            }

            blockX = getRandomOffset(
                    level.getRandom(),
                    housingPos.getX(),
                    area.getX()
            );
            blockZ = getRandomOffset(
                    level.getRandom(),
                    housingPos.getZ(),
                    area.getZ()
            );
        }

        return storedData;
    }

    private static int getRandomOffset(
            RandomSource random,
            int centrePos,
            int offset
    ) {
        return centrePos + random.nextInt(offset) - offset / 2;
    }

    private static boolean tryTickColumn(
            Level level,
            int x,
            int z,
            int maxY,
            int minY
    ) {
        for (int y = maxY; y >= minY; y--) {
            BlockPos pos = new BlockPos(x, y, z);

            if (!level.hasChunkAt(pos)) {
                return false;
            }

            BlockState state = level.getBlockState(pos);
            Block block = state.getBlock();

            if (state.isRandomlyTicking()
                    && block instanceof BonemealableBlock) {
                level.scheduleTick(pos, block, 5);
                return true;
            }
        }

        return false;
    }
}
