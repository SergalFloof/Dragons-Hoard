package dragonshoard.arboretum.arboriculture.genetics.alleles;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.arboriculture.IAlleleFruit;
import dragonshoard.arboretum.api.arboriculture.IFruitProvider;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.genetics.alleles.AlleleCategorized;

public class AlleleFruit extends AlleleCategorized implements IAlleleFruit {
	private final IFruitProvider provider;

	public AlleleFruit(String name, IFruitProvider provider) {
		this(name, provider, false);
	}

	public AlleleFruit(String name, IFruitProvider provider, boolean isDominant) {
		super(Constants.MOD_ID, "fruit", name, isDominant);
		this.provider = provider;
	}

	@Override
	public IFruitProvider getProvider() {
		return this.provider;
	}

	@Override
	public String getName() {
		return getProvider().getDescription();
	}

	@Override
	public String getAlleleName() {
		return getProvider().getDescription();
	}

	@Nullable
	@Override
	public String getModelName() {
		return getProvider().getModelName();
	}


	@Override
	public String getModID() {
		return getProvider().getModID();
	}

	@Override
	public int compareTo(IAlleleFruit o) {
		return 0;
	}
}
