package forestry.api.arboriculture;

import forestry.api.genetics.IMutationBuilder;

public interface ITreeMutationBuilder extends IMutationBuilder {
	@Override
	ITreeMutation build();
}
