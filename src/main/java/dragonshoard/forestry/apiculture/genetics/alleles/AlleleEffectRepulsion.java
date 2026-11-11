
package dragonshoard.forestry.apiculture.genetics.alleles;

import java.util.List;

import net.minecraft.world.entity.ai.goal.WrappedGoal;
import net.minecraft.world.entity.monster.Monster;

import dragonshoard.forestry.api.apiculture.IBeeGenome;
import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.genetics.IEffectData;
import dragonshoard.forestry.apiculture.entities.AIAvoidPlayers;

public class AlleleEffectRepulsion extends AlleleEffectThrottled {

    public AlleleEffectRepulsion() {
        super("repulsion", false, 100, true, true);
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

        for (Monster monster : monsters) {
            if (!isMobAvoidingPlayers(monster)) {
                monster.goalSelector.addGoal(
                        3,
                        new AIAvoidPlayers(monster, 6.0F, 0.25F, 0.3F)
                );
            }
        }

        return storedData;
    }

    private boolean isMobAvoidingPlayers(Monster monster) {
        for (WrappedGoal goal : monster.goalSelector.getAvailableGoals()) {
            if (goal.getGoal() instanceof AIAvoidPlayers) {
                return true;
            }
        }

        return false;
    }
}
