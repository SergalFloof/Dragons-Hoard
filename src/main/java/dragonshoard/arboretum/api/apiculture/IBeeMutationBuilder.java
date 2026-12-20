package dragonshoard.arboretum.api.apiculture;

import dragonshoard.arboretum.api.genetics.IMutationBuilder;

public interface IBeeMutationBuilder extends IMutationBuilder {
	@Override
	IBeeMutation build();
}
