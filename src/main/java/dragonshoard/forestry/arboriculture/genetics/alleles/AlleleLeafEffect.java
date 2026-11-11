
package forestry.arboriculture.genetics.alleles;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import forestry.api.arboriculture.IAlleleLeafEffect;
import forestry.api.arboriculture.ITreeGenome;
import forestry.api.genetics.IEffectData;
import forestry.core.config.Constants;
import forestry.core.genetics.alleles.AlleleCategorized;

public class AlleleLeafEffect extends AlleleCategorized implements IAlleleLeafEffect {

    protected AlleleLeafEffect(String valueName, boolean isDominant) {
        super(Constants.MOD_ID, "leaves", valueName, isDominant);
    }

    @Override
    public boolean isCombinable() {
        return true;
    }

    @Override
    public IEffectData validateStorage(IEffectData storedData) {
        return storedData;
    }

    @Override
    public IEffectData doEffect(
            ITreeGenome genome,
            IEffectData storedData,
            Level level,
            BlockPos pos) {
        return storedData;
    }
}
