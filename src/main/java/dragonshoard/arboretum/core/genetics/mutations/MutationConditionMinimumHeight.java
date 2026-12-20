
package dragonshoard.arboretum.core.genetics.mutations;

import dragonshoard.arboretum.api.climate.IClimateProvider;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IGenome;
import dragonshoard.arboretum.api.genetics.IMutationCondition;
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
