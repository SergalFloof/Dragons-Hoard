package dragonshoard.arboretum.core.genetics.alleles;

import dragonshoard.arboretum.api.genetics.EnumTolerance;
import dragonshoard.arboretum.api.genetics.IAlleleTolerance;

public class AlleleTolerance extends AlleleCategorized implements IAlleleTolerance {

	private final EnumTolerance value;

	public AlleleTolerance(String modId, String category, String name, EnumTolerance value, boolean isDominant) {
		super(modId, category, name, isDominant);
		this.value = value;
	}

	@Override
	public EnumTolerance getValue() {
		return value;
	}
}
