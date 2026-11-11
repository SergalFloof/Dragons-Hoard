package forestry.core.tiles;

import forestry.api.core.EnumHumidity;
import forestry.api.core.EnumTemperature;

public interface IClimatised {

	EnumTemperature getTemperature();

	EnumHumidity getHumidity();

	float getExactTemperature();

	float getExactHumidity();
}
