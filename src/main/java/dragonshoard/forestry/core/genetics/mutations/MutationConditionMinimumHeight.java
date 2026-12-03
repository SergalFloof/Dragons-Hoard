
package dragonshoard.forestry.core.genetics.mutations;

import dragonshoard.forestry.api.climate.IClimateProvider;
import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IGenome;
import dragonshoard.forestry.api.genetics.IMutationCondition;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class MutationConditionMinimumHeight implements IMutationCondition {

    private final int minimumHeight;

    public MutationConditionMinimumHeight(int minimumHeight) {
        this.minimumHeight = minimumHeight;
    }

    @Override
    public float getChance(
            Level world,
            BlockPos pos,
            IAllele allele0,
            IAllele allele1,
            IGenome genome0,
            IGenome genome1,
            IClimateProvider climate) {

        return pos.getY() >= minimumHeight ? 1.0F : 0.0F;
    }

    @Override
    public String getDescription() {
        return "Minimum height from bedrock of " + minimumHeight;
    }
}
