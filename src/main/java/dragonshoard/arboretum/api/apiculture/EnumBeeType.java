package dragonshoard.arboretum.api.apiculture;

import java.util.Locale;

import dragonshoard.arboretum.api.genetics.ISpeciesType;

public enum EnumBeeType implements ISpeciesType {
	DRONE, PRINCESS, QUEEN, LARVAE;

	public static final EnumBeeType[] VALUES = values();

	private final String name;

	EnumBeeType() {
		this.name = this.toString().toLowerCase(Locale.ENGLISH);
	}

	public String getName() {
		return name;
	}
}
