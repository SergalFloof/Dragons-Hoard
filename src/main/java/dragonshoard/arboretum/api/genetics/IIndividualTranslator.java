package dragonshoard.arboretum.api.genetics;

import javax.annotation.Nullable;

public interface IIndividualTranslator<I extends IIndividual, O> {
	@Nullable
	I getIndividualFromObject(O objectToTranslator);
}
