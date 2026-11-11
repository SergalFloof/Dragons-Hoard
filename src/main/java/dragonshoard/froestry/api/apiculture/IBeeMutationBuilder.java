package forestry.api.apiculture;

import forestry.api.genetics.IMutationBuilder;

public interface IBeeMutationBuilder extends IMutationBuilder {
	@Override
	IBeeMutation build();
}
