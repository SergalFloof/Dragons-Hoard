package dragonshoard.binnie.botany.genetics.allele;

import dragonshoard.binnie.botany.api.genetics.IAlleleFlowerEffect;
import dragonshoard.binnie.botany.api.genetics.IFlowerGenome;
import dragonshoard.binnie.core.Constants;
import dragonshoard.forestry.api.genetics.IEffectData;
import net.minecraft.world.World;

public class AlleleEffectNone implements IAlleleFlowerEffect {
	@Override
	public boolean isCombinable() {
		return true;
	}

	@Override
	public IEffectData validateStorage(IEffectData storedData) {
		return storedData;
	}

	@Override
	public String getUID() {
		return String.format("%s.flowers.effect.%s.name", Constants.BOTANY_MOD_ID, getName().toLowerCase());
	}

	@Override
	public boolean isDominant() {
		return false;
	}

	@Override
	@SuppressWarnings("deprecation")
	public String getName() {
		return "None";
	}

	@Override
	public IEffectData doEffect(IFlowerGenome genome, IEffectData effect, World world, int x, int y, int z) {
		return effect;
	}

	@Override
	public String getUnlocalizedName() {
		return getUID();
	}
}
