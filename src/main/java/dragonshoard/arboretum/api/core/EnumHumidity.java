package dragonshoard.arboretum.api.core;

/**
 * Many things Forestry uses temperature and humidity of a biome to determine
 * whether they can work or spawn at a given location, and how they behave.
 * <p>
 * This enum concerns humidity.
 */
public enum EnumHumidity {
	ARID("Arid", 0xaad0db),
	NORMAL("Normal", 0x4b7bff),
	/**
	 * Corresponds to biomes with high humidity.
	 */
	DAMP("Damp", 0x6e56b3);

	public static final EnumHumidity[] VALUES = values();

	public final String name;
	public final int color;

	EnumHumidity(String name, int color) {
		this.name = name;
		this.color = color;
	}

	public String getName() {
		return this.name;
	}

	/**
	 * Determines the EnumHumidity from a floating-point representation of
	 * Minecraft biome downfall.
	 *
	 * @param rawHumidity raw downfall value
	 * @return EnumHumidity corresponding to the downfall value
	 */
	public static EnumHumidity getFromValue(float rawHumidity) {
		if (rawHumidity > 0.85f) {
			return DAMP;
		} else if (rawHumidity >= 0.3f) {
			return NORMAL;
		} else {
			return ARID;
		}
	}
}