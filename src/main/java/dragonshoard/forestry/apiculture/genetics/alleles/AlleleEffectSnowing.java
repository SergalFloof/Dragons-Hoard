
package dragonshoard.forestry.apiculture.genetics.alleles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.core.EnumTemperature;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.render.ParticleRender;
import dragonshoard.forestry.core.utils.VectUtil;

public class AlleleEffectSnowing extends AlleleEffectThrottled {

    public AlleleEffectSnowing() {
        super("snowing", false, 20, true, true);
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

        Vec3i area = getModifiedArea(genome, housing);
        Vec3i offset = VectUtil.scale(area, -0.5F);

        BlockPos randomPos = VectUtil.getRandomPositionInArea(
                level.getRandom(),
                area
        );

        BlockPos pos = randomPos.offset(housing.getCoordinates()).offset(offset);

        // Put snow on a solid surface.
        if (!level.hasChunkAt(pos)) {
            return storedData;
        }

        BlockPos groundPos = pos.below();

        if (!level.getBlockState(groundPos).isFaceSturdy(
                level,
                groundPos,
                Direction.UP
        )) {
            return storedData;
        }

        BlockState state = level.getBlockState(pos);

        if (state.is(Blocks.SNOW)) {
            int layers = state.getValue(SnowLayerBlock.LAYERS);

            if (layers < 8) {
                level.setBlock(
                        pos,
                        state.setValue(SnowLayerBlock.LAYERS, layers + 1),
                        3
                );
            } else {
                level.setBlock(pos, Blocks.SNOW_BLOCK.defaultBlockState(), 3);
            }
        } else if (state.canBeReplaced()) {
            level.setBlock(pos, Blocks.SNOW.defaultBlockState(), 3);
        }

        return storedData;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public IEffectData doFX(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();

        if (level.getRandom().nextInt(3) == 0) {
            Vec3i area = getModifiedArea(genome, housing);
            Vec3i offset = VectUtil.scale(area, -0.5F);

            BlockPos spawn = VectUtil.getRandomPositionInArea(
                    level.getRandom(),
                    area
            ).offset(housing.getCoordinates()).offset(offset);

            ParticleRender.addEntitySnowFX(
                    level,
                    spawn.getX(),
                    spawn.getY(),
                    spawn.getZ()
            );

            return storedData;
        }

        return super.doFX(genome, storedData, housing);
    }
}
