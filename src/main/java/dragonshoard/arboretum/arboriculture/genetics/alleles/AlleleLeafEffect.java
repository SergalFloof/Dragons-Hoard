
package dragonshoard.arboretum.arboriculture.genetics.alleles;

import dragonshoard.arboretum.api.arboriculture.IAlleleLeafEffect;
import dragonshoard.arboretum.api.arboriculture.ITreeGenome;
import dragonshoard.arboretum.api.genetics.IEffectData;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleCategorized;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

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
