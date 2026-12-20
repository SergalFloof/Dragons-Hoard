
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.utils.DamageSourceForestry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.player.Player;

public class AlleleEffectMisanthrope extends AlleleEffectThrottled {

	private static final ResourceKey<DamageType> DAMAGE_TYPE =
	        ResourceKey.create(
	                Registries.DAMAGE_TYPE,
	                new ResourceLocation(Constants.MOD_ID, "bee.end")
	        );

    public AlleleEffectMisanthrope() {
        super("misanthrope", true, 20, false, false);
    }

    @Override
    public IEffectData doEffectThrottled(
            IBeeGenome genome,
            IEffectData storedData,
            IBeeHousing housing
    ) {
        List<Player> players = getEntitiesInRange(
                genome,
                housing,
                Player.class
        );

        var damageType = housing.getWorldObj()
                .registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DAMAGE_TYPE);

        DamageSourceForestry damageSource =
                new DamageSourceForestry(damageType);

        for (Player player : players) {
            int damage = 4;

            int armorCount = BeeManager.armorApiaristHelper.wearsItems(
                    player,
                    getUID(),
                    true
            );

            damage -= armorCount;

            if (damage <= 0) {
                continue;
            }

            player.hurt(damageSource, damage);
        }

        return storedData;
    }
}
