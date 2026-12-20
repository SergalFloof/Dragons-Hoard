
package dragonshoard.arboretum.apiculture.genetics.alleles;

import java.util.List;

import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.apiculture.IBeeHousing;
import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraft.world.entity.player.Player;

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
