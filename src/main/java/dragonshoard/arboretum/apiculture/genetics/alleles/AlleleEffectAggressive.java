
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.utils.DamageSourceForestry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;

public class AlleleEffectAggressive extends AlleleEffectThrottled {

	private static final ResourceKey<DamageType> DAMAGE_TYPE =
	        ResourceKey.create(
	                Registries.DAMAGE_TYPE,
	                new ResourceLocation(Constants.MOD_ID, "bee.aggressive")
	        );

    public AlleleEffectAggressive() {
        super("aggressive", true, 40, false, false);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        List<LivingEntity> entities = getEntitiesInRange(
                genome,
                housing,
                LivingEntity.class
        );

        for (LivingEntity entity : entities) {
            int damage = 4;

            // Apiarist armor reduces the damage dealt by aggressive bees.
            int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                    entity,
                    getUID(),
                    true
            );

            damage -= armorCount;

            if (damage <= 0) {
                continue;
            }

            DamageSourceForestry damageSource = new DamageSourceForestry(
                    housing.getWorldObj()
                            .registryAccess()
                            .registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DAMAGE_TYPE)
            );

            entity.hurt(damageSource, damage);
        }

        return storedData;
    }
}
