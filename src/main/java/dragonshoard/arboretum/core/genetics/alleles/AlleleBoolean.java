package dragonshoard.arboretum.core.genetics.alleles;

import dragonshoard.arboretum.api.genetics.IAlleleBoolean;

public class AlleleBoolean extends AlleleCategorized implements IAlleleBoolean {

	private final boolean value;

	public AlleleBoolean(String modId, String category, boolean value, boolean isDominant) {
		super(modId, category, Boolean.toString(value), isDominant);
		this.value = value;
	}

	@Override
	public boolean getValue() {
		return value;
	}

}
