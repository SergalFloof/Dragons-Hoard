package forestry.api.lepidopterology;

import java.util.Locale;

import forestry.api.genetics.ISpeciesType;

public enum EnumFlutterType implements ISpeciesType {
	BUTTERFLY, SERUM, CATERPILLAR, COCOON;

	public static final EnumFlutterType[] VALUES = values();

	public String getName() {
		return toString().toLowerCase(Locale.ENGLISH);
	}
}
