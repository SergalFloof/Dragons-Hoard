
package forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.world.entity.player.Player;

import forestry.api.apiculture.IBeeGenome;
import forestry.api.apiculture.IBeeHousing;
import forestry.api.genetics.IEffectData;

public class AlleleEffectExploration extends AlleleEffectThrottled {

    public AlleleEffectExploration() {
        super("exploration", false, 80, true, false);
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

        for (Player player : players) {
            player.giveExperiencePoints(2);
        }

        return storedData;
    }
}
