package dragonshoard.arboretum.core.genetics;

import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IClassification;

public interface IBranchDefinition {
	IAllele[] getTemplate();

	IClassification getBranch();
}
