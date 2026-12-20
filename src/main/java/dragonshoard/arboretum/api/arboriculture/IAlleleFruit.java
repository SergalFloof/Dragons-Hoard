package dragonshoard.arboretum.api.arboriculture;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.genetics.IAlleleProperty;

/**
 * Simple allele encapsulating an {@link IFruitProvider}.
 */
public interface IAlleleFruit extends IAlleleProperty<IAlleleFruit> {

	IFruitProvider getProvider();

	@Nullable
	String getModelName();

}
