
package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.world.entity.player.Player;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.genetics.IEffectData;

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
