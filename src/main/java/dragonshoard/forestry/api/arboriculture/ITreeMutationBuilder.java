package dragonshoard.forestry.api.arboriculture;

import dragonshoard.forestry.api.genetics.IMutationBuilder;

public interface ITreeMutationBuilder extends IMutationBuilder {
	@Override
	ITreeMutation build();
}
