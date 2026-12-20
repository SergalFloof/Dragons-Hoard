package dragonshoard.arboretum.core.genetics.alleles;

import dragonshoard.arboretum.api.genetics.IAlleleFloat;

public class AlleleFloat extends AlleleCategorized implements IAlleleFloat {

	private final float value;

	public AlleleFloat(String modId, String category, String valueName, float value, boolean isDominant) {
		super(modId, category, valueName, isDominant);
		this.value = value;
	}

	@Override
	public float getValue() {
		return value;
	}
}
