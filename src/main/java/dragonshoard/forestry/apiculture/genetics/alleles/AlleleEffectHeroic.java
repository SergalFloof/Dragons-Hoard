
package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.monster.Monster;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.utils.DamageSourceForestry;

public class AlleleEffectHeroic extends AlleleEffectThrottled {

	private static final ResourceKey<DamageType> DAMAGE_TYPE =
	        ResourceKey.create(
	                Registries.DAMAGE_TYPE,
	                new ResourceLocation(Constants.MOD_ID, "bee.heroic")
	        );

    public AlleleEffectHeroic() {
        super("heroic", false, 40, true, false);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        List<Monster> monsters = getEntitiesInRange(
                genome,
                housing,
                Monster.class
        );

        var damageType = housing.getWorldObj()
                .registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DAMAGE_TYPE);

        DamageSourceForestry damageSource =
                new DamageSourceForestry(damageType);

        for (Monster monster : monsters) {
            monster.hurt(damageSource, 2.0F);
        }

        return storedData;
    }
}
