
package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.genetics.EffectData;
import dragonshoard.forestry.core.utils.VectUtil;

public class AlleleEffectFungification extends AlleleEffectThrottled {

    private static final int MAX_BLOCK_FIND_TRIES = 10;
    private static final int ENTITY_THROTTLE = 6;

    public AlleleEffectFungification() {
        super("mycophilic", true, 20, false, false);
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        if (storedData instanceof EffectData effectData
                && effectData.getIntSize() == 2) {
            return storedData;
        }

        return new EffectData(2, 0);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        doBlockEffect(genome, housing);

        int entityThrottle = storedData.getInteger(1);

        if (entityThrottle >= ENTITY_THROTTLE) {
            doEntityEffect(genome, housing);
            entityThrottle = 0;
        } else {
            entityThrottle++;
        }

        storedData.setInteger(1, entityThrottle);
        return storedData;
    }

    private void doBlockEffect(IBeeGenome genome, IBeeHousing housing) {
        Level level = housing.getWorldObj();
        BlockPos housingPos = housing.getCoordinates();
        Vec3i area = getModifiedArea(genome, housing);

        Vec3i halfArea = new Vec3i(
                area.getX() / 2,
                area.getY() / 2,
                area.getZ() / 2
        );

        for (int attempt = 0; attempt < MAX_BLOCK_FIND_TRIES; attempt++) {
            BlockPos pos = VectUtil.getRandomPositionInArea(
                    level.getRandom(),
                    area
            ).subtract(halfArea).offset(housingPos);

            if (!level.hasChunkAt(pos)) {
                continue;
            }

            BlockState blockState = level.getBlockState(pos);

            if (convertToMycelium(level, blockState, pos)) {
                return;
            }

            if (growGiantMushroom(level, blockState, pos)) {
                return;
            }
        }
    }

    private static void doEntityEffect(
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        List<Cow> cows = getEntitiesInRange(genome, housing, Cow.class);

        for (Cow cow : cows) {
            if (convertCowToMooshroom(cow)) {
                return;
            }
        }
    }

    private static boolean convertToMycelium(
            Level level,
            BlockState blockState,
            BlockPos pos
    ) {
        if (blockState.is(Blocks.GRASS_BLOCK)
                || (blockState.is(Blocks.DIRT) && level.canSeeSky(pos))) {
            level.setBlock(pos, Blocks.MYCELIUM.defaultBlockState(), 3);
            return true;
        }

        return false;
    }

    private static boolean growGiantMushroom(
            Level level,
            BlockState blockState,
            BlockPos pos
    ) {
    	if (blockState.getBlock() instanceof BonemealableBlock growable
    	        && growable.isValidBonemealTarget(level, pos, blockState, false)) {
            if (level instanceof ServerLevel serverLevel
                    && growable.isBonemealSuccess(
                            level,
                            level.random,
                            pos,
                            blockState
                    )) {
                growable.performBonemeal(
                        serverLevel,
                        level.random,
                        pos,
                        blockState
                );
                return true;
            }
        }

        return false;
    }

    private static boolean convertCowToMooshroom(Cow cow) {
        if (cow instanceof MushroomCow || !(cow.level() instanceof ServerLevel level)) {
            return false;
        }

        MushroomCow mooshroom = EntityType.MOOSHROOM.create(level);

        if (mooshroom == null) {
            return false;
        }

        mooshroom.moveTo(
                cow.getX(),
                cow.getY(),
                cow.getZ(),
                cow.getYRot(),
                cow.getXRot()
        );

        mooshroom.setYRot(cow.getYRot());
        mooshroom.setXRot(cow.getXRot());
        mooshroom.setYBodyRot(cow.yBodyRot);
        mooshroom.setHealth(cow.getHealth());

        if (!level.addFreshEntity(mooshroom)) {
            return false;
        }

        cow.discard();

        level.sendParticles(
                ParticleTypes.EXPLOSION,
                cow.getX(),
                cow.getY() + cow.getBbHeight() / 2.0D,
                cow.getZ(),
                1,
                0.0D,
                0.0D,
                0.0D,
                0.0D
        );

        return true;
    }
}
