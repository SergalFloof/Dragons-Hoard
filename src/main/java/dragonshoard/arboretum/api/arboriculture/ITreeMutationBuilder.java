package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.genetics.IMutationBuilder;

public interface ITreeMutationBuilder extends IMutationBuilder {
	@Override
	ITreeMutation build();
}
