
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.apiculture.blocks.BlockAlveary;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.utils.DamageSourceForestry;
import dragonshoard.core.util.CoreBlockUtil;
import dragonshoard.core.util.VectUtil;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class AlleleEffectRadioactive extends AlleleEffectThrottled {

	private static final ResourceKey<DamageType> DAMAGE_TYPE =
	        ResourceKey.create(
	                Registries.DAMAGE_TYPE,
	                new ResourceLocation(Constants.MOD_ID, "bee.radioactive")
	        );

    public AlleleEffectRadioactive() {
        super("radioactive", true, 40, false, true);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        harmEntities(genome, housing);

        return destroyEnvironment(genome, storedData, housing);
    }

    private void harmEntities(
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();

        var damageType = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DAMAGE_TYPE);

        DamageSourceForestry damageSource =
                new DamageSourceForestry(damageType);

        List<LivingEntity> entities = getEntitiesInRange(
                genome,
                housing,
                LivingEntity.class
        );

        for (LivingEntity entity : entities) {
            int damage = 8;

            // Apiarist armor reduces radioactive damage by two per piece.
            int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                    entity,
                    getUID(),
                    true
            );

            damage -= armorCount * 2;

            if (damage <= 0) {
                continue;
            }

            entity.hurt(damageSource, damage);
        }
    }

    private static IEffectData destroyEnvironment(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();
        Vec3i area = VectUtil.scale(genome.getTerritory(), 2);
        Vec3i offset = VectUtil.scale(area, -0.5F);
        BlockPos housingPos = housing.getCoordinates();

        for (int i = 0; i < 20; i++) {
            BlockPos randomPos = VectUtil.getRandomPositionInArea(
                    level.getRandom(),
                    area
            );

            BlockPos pos = randomPos.offset(housingPos).offset(offset);

            if (pos.getY() <= 1 || pos.getY() >= level.getMaxBuildHeight()) {
                continue;
            }

            // Do not destroy the housing itself or blocks beneath it.
            if (pos.getX() == housingPos.getX()
                    && pos.getZ() == housingPos.getZ()
                    && pos.getY() <= housingPos.getY()) {
                continue;
            }

            if (!level.hasChunkAt(pos) || level.isEmptyBlock(pos)) {
                continue;
            }

            BlockState blockState = level.getBlockState(pos);

            if (blockState.getBlock() instanceof BlockAlveary) {
                continue;
            }

            if (CoreBlockEntityUtil.getTile(level, pos, dragonshoard.arboretum.api.apiculture.IBeeHousing.class) != null) {
                continue;
            }

            if (blockState.getDestroySpeed(level, pos) < 0.0F) {
                continue;
            }

            CoreBlockUtil.setBlockToAirWithSound(level, pos, blockState);
            break;
        }

        return storedData;
    }
}
