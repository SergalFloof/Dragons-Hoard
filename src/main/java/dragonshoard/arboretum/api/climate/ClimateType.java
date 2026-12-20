package dragonshoard.arboretum.api.climate;

import java.util.Locale;

/**
 * This enum contains the two climate types that forestry uses.
 */
public enum ClimateType {
	TEMPERATURE, HUMIDITY;

	public String getName() {
		return name().toLowerCase(Locale.ENGLISH);
	}

}
