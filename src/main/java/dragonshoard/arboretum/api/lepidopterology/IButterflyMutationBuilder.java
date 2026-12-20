package dragonshoard.arboretum.api.lepidopterology;

import dragonshoard.arboretum.api.genetics.IMutationBuilder;

public interface IButterflyMutationBuilder extends IMutationBuilder {
	@Override
	IButterflyMutation build();
}
