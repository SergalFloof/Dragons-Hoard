package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.forestry.api.genetics.IAlleleEffect;
import dragonshoard.forestry.api.genetics.IEffectData;
import net.minecraft.world.level.Level;


public interface IAlleleFlowerEffect extends IAlleleEffect {
	IEffectData doEffect(IFlowerGenome genome, IEffectData effect, Level level, int x, int y, int z);
}
