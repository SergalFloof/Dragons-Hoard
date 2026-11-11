package dragonshoard.forestry.core.items;

import java.util.Locale;

public enum EnumContainerType {
	GLASS, JAR, CAN, CAPSULE, REFRACTORY;

	private final String name;

	EnumContainerType() {
		this.name = name().toLowerCase(Locale.ENGLISH).replace('_', '.');
	}

	public String getName() {
		return name;
	}
}
