package dragonshoard.forestry.core.genetics;

import dragonshoard.forestry.api.genetics.IAllele;
import dragonshoard.forestry.api.genetics.IClassification;

public interface IBranchDefinition {
	IAllele[] getTemplate();

	IClassification getBranch();
}
