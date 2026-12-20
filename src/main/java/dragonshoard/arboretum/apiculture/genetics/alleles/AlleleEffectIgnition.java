
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.render.ParticleRender;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class AlleleEffectIgnition extends AlleleEffectThrottled {

    private static final int IGNITION_CHANCE = 50;
    private static final int FIRE_DURATION = 500;

    public AlleleEffectIgnition() {
        super("ignition", false, 20, false, true);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        Level level = housing.getWorldObj();

        List<LivingEntity> entities = getEntitiesInRange(
                genome,
                housing,
                LivingEntity.class
        );

        for (LivingEntity entity : entities) {
            int chance = IGNITION_CHANCE;
            int duration = FIRE_DURATION;

            // Apiarist armor reduces the chance and duration of ignition.
            int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                    entity,
                    getUID(),
                    true
            );

            if (armorCount > 3) {
                continue;
            } else if (armorCount > 2) {
                chance = 5;
                duration = 50;
            } else if (armorCount > 1) {
                chance = 20;
                duration = 200;
            } else if (armorCount > 0) {
                chance = 35;
                duration = 350;
            }

            if (level.getRandom().nextInt(1000) >= chance) {
                continue;
            }

            entity.setSecondsOnFire(duration);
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

        if (level.getRandom().nextBoolean()) {
            super.doFX(genome, storedData, housing);
        } else {
            Vec3 beeFXCoordinates = housing.getBeeFXCoordinates();

            ParticleRender.addEntityIgnitionFX(
                    level,
                    beeFXCoordinates.x,
                    beeFXCoordinates.y + 0.5D,
                    beeFXCoordinates.z
            );
        }

        return storedData;
    }
}
