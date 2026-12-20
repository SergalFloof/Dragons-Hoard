package dragonshoard.arboretum.api.botany.genetics;

import dragonshoard.arboretum.api.genetics.IAlleleEffect;
import dragonshoard.arboretum.api.genetics.IEffectData;
import net.minecraft.world.level.Level;


public interface IAlleleFlowerEffect extends IAlleleEffect {
	IEffectData doEffect(IFlowerGenome genome, IEffectData effect, Level level, int x, int y, int z);
}
