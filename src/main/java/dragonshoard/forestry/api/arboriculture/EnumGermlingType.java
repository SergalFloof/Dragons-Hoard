package dragonshoard.forestry.api.arboriculture;

import dragonshoard.forestry.api.genetics.ISpeciesType;

public enum EnumGermlingType implements ISpeciesType {
	SAPLING("sapling"), POLLEN("pollen");

	public static final EnumGermlingType[] VALUES = values();

	private final String name;

	EnumGermlingType(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

}
