package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.genetics.ISpeciesType;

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
