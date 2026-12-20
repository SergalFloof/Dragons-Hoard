
package dragonshoard.arboretum.apiculture.genetics;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.apiculture.genetics.alleles.AlleleEffect;
import net.minecraft.world.entity.LivingEntity;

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
