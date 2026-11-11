package forestry.api.lepidopterology;

import forestry.api.genetics.IMutationBuilder;

public interface IButterflyMutationBuilder extends IMutationBuilder {
	@Override
	IButterflyMutation build();
}
