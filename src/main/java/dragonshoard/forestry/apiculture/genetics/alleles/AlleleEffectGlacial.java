
package dragonshoard.forestry.apiculture.genetics.alleles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.utils.VectUtil;

public class AlleleEffectGlacial extends AlleleEffectThrottled {

    public AlleleEffectGlacial() {
        super("glacial", false, 200, true, false);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        EnumTemperature temperature = housing.getTemperature();

        switch (temperature) {
            case HELLISH:
            case HOT:
            case WARM:
                return storedData;
            default:
                break;
        }

        Vec3i area = genome.getTerritory();
        Vec3i offset = VectUtil.scale(area, -0.5F);
        BlockPos housingPos = housing.getCoordinates();

        for (int i = 0; i < 10; i++) {
            BlockPos randomPos = VectUtil.getRandomPositionInArea(
                    level.getRandom(),
                    area
            );

            BlockPos pos = VectUtil.add(
                    randomPos,
                    housingPos,
                    offset
            );

            if (!level.hasChunkAt(pos)) {
                continue;
            }

            // Freeze source water when the space above it is empty.
            if (level.getBlockState(pos).is(Blocks.WATER)
                    && level.isEmptyBlock(pos.above())) {
                level.setBlock(pos, Blocks.ICE.defaultBlockState(), 3);
            }
        }

        return storedData;
    }
}
