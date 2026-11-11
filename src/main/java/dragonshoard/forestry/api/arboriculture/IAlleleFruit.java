package forestry.api.arboriculture;

import javax.annotation.Nullable;

import forestry.api.genetics.IAlleleProperty;

/**
 * Simple allele encapsulating an {@link IFruitProvider}.
 */
public interface IAlleleFruit extends IAlleleProperty<IAlleleFruit> {

	IFruitProvider getProvider();

	@Nullable
	String getModelName();

}
