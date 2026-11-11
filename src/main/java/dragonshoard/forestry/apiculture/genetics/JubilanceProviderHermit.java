
package dragonshoard.forestry.apiculture.genetics;

import java.util.List;

import net.minecraft.world.entity.LivingEntity;

import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.apiculture.genetics.alleles.AlleleEffect;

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
