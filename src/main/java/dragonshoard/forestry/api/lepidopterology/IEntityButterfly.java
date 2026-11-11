package dragonshoard.forestry.api.lepidopterology;

import javax.annotation.Nullable;

import net.minecraft.world.entity.Mob;
import dragonshoard.forestry.api.genetics.IIndividual;

public interface IEntityButterfly {

	void changeExhaustion(int change);

	int getExhaustion();

	IButterfly getButterfly();

	/**
	 * @return The entity as a Mob to avoid casting.
	 */
	Mob getEntity();

	@Nullable
	IIndividual getPollen();

	void setPollen(@Nullable IIndividual pollen);

	boolean canMateWith(IEntityButterfly butterfly);

	boolean canMate();
}