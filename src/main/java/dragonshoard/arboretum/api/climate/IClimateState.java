package dragonshoard.arboretum.api.climate;

import java.util.function.Function;

import dragonshoard.arboretum.api.core.EnumHumidity;
import dragonshoard.arboretum.api.core.EnumTemperature;
import net.minecraft.world.level.biome.Biome;

/**
 * A {@link IClimateState} is used to store and handle temperature and humidity.
 * <p>
 * The values are oriented on the values of {@link Biome#temperature()} and
 * {@link Biome#downfall()}.
 * <p>
 * If either value would be Float.NaN after an operation,
 * {@link IClimateStateHelper#absent()} will be returned instead of the state.
 * <p>
 * {@link IClimateStateHelper} at {@link ClimateManager#stateHelper} provides
 * helper methods to create and handle climate states.
 */
public interface IClimateState {

	/**
	 * @return The exact temperature value of this climate state.
	 */
	float getTemperature();

	/**
	 * @return The enum temperature value of this climate state.
	 */
	default EnumTemperature getTemperatureEnum() {
		return EnumTemperature.getFromValue(getTemperature());
	}

	/**
	 * @return The exact humidity value of this climate state.
	 */
	float getHumidity();

	/**
	 * @return The enum humidity value of this climate state.
	 */
	default EnumHumidity getHumidityEnum() {
		return EnumHumidity.getFromValue(getHumidity());
	}

	/**
	 * @return The climate value of the given type.
	 */
	default float getClimate(ClimateType type) {
		return type == ClimateType.HUMIDITY ? getHumidity() : getTemperature();
	}

	IClimateState addTemperature(float temperature);

	IClimateState addHumidity(float humidity);

	IClimateState add(IClimateState state);

	default IClimateState add(ClimateType type, float value) {
		return type == ClimateType.HUMIDITY ? addHumidity(value) : addTemperature(value);
	}

	IClimateState setTemperature(float temperature);

	IClimateState setHumidity(float humidity);

	IClimateState setClimate(float temperature, float humidity);

	default IClimateState setClimate(ClimateType type, float value) {
		return type == ClimateType.HUMIDITY ? setHumidity(value) : setTemperature(value);
	}

	IClimateState multiply(double factor);

	default IClimateState subtractTemperature(float value) {
		return addTemperature(-value);
	}

	default IClimateState subtractHumidity(float value) {
		return addHumidity(-value);
	}

	IClimateState subtract(IClimateState state);

	default IClimateState subtract(ClimateType type, float value) {
		return type == ClimateType.HUMIDITY ? subtractHumidity(value) : subtractTemperature(value);
	}

	IClimateState map(Function<Float, Float> mapper);

	/**
	 * @param mutable Whether the copy should be mutable or immutable.
	 * @return A copy of this state.
	 */
	IClimateState copy(boolean mutable);

	/**
	 * @return A copy of this state if it is mutable, or this immutable state otherwise.
	 */
	IClimateState copy();

	/**
	 * @return A mutable copy if this state is immutable, or this state if it is mutable.
	 */
	IClimateState toMutable();

	/**
	 * @return An immutable copy if this state is mutable, or this state if it is immutable.
	 */
	IClimateState toImmutable();

	/**
	 * @return Whether both climate values are present and neither is Float.NaN.
	 */
	boolean isPresent();

	/**
	 * @return Whether the state is mutable.
	 */
	boolean isMutable();

	/**
	 * @return Whether both values are between 0 and 2.0.
	 * @see IClimateStateHelper#clamp(IClimateState)
	 */
	boolean isClamped();
}