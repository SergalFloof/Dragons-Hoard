
package forestry.apiculture.genetics;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;

import forestry.api.apiculture.IAlleleBeeSpecies;
import forestry.api.apiculture.IBeeGenome;
import forestry.api.apiculture.IBeeHousing;
import forestry.apiculture.genetics.alleles.AlleleEffect;

/**
 * Hermits will not produce if there are any other living creatures nearby.
 */
public class JubilanceProviderHermit extends JubilanceDefault {

    @Override
    public boolean isJubilant(
            IAlleleBeeSpecies species,
            IBeeGenome genome,
            IBeeHousing housing
    ) {
        List<LivingEntity> entities = AlleleEffect.getEntitiesInRange(
                genome,
                housing,
                LivingEntity.class
        );

        return entities.isEmpty();
    }
}
