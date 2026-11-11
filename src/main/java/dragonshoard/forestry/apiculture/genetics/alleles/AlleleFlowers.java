package dragonshoard.forestry.apiculture.genetics.alleles;

import dragonshoard.forestry.api.genetics.IAlleleFlowers;
import dragonshoard.forestry.api.genetics.IFlowerProvider;
import dragonshoard.forestry.core.genetics.alleles.AlleleCategorized;

public class AlleleFlowers extends AlleleCategorized implements IAlleleFlowers {

	private final IFlowerProvider provider;

	public AlleleFlowers(String modId, String category, String name, IFlowerProvider provider, boolean isDominant) {
		super(modId, category, name, isDominant);
		this.provider = provider;
	}

	@Override
	public IFlowerProvider getProvider() {
		return provider;
	}

	@Override
	public String getName() {
		return getProvider().getDescription();
	}

	@Override
	public String getAlleleName() {
		return getProvider().getDescription();
	}
}
