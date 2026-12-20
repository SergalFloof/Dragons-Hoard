package dragonshoard.arboretum.api.climate;

import net.minecraft.nbt.CompoundTag;

/**
 * Contains methods to create {@link IClimateState}s or to get constant and immutable
 * {@link IClimateState}s like {@link #zero()}, {@link #min()}, {@link #max()} or
 * {@link #absent()}.
 */
public interface IClimateStateHelper {

	/**
	 * Creates a climate state of the given two climate values.
	 *
	 * @param temperature The temperature value of the new state.
	 * @param humidity    The humidity value of the new state.
	 * @return A newly created state that contains the given values.
	 */
	IClimateState create(float temperature, float humidity);

	/**
	 * Creates a climate state of the given two climate values.
	 *
	 * @param temperature The temperature value of the new state.
	 * @param humidity    The humidity value of the new state.
	 * @param mutable     Whether the new state should be mutable.
	 * @return A newly created state that contains the given values.
	 */
	IClimateState create(float temperature, float humidity, boolean mutable);

	/**
	 * Creates a copy of the given state.
	 *
	 * @param climateState The state that should be copied.
	 * @return A copy of the given state.
	 */
	IClimateState create(IClimateState climateState);

	/**
	 * Creates a copy of the given state.
	 *
	 * @param climateState The state that should be copied.
	 * @param mutable      Whether the copy should be mutable.
	 * @return A copy of the given state.
	 */
	IClimateState create(IClimateState climateState, boolean mutable);

	/**
	 * Creates a state containing the given value for the specified type and 0.0F for the other type.
	 *
	 * @param type  The type of the given value.
	 * @param value The value of the given type.
	 * @return A state containing the given value and zero for the other type.
	 */
	IClimateState create(ClimateType type, float value);

	/**
	 * Creates a state based on the data in the given compound.
	 *
	 * @param compound The compound containing the data.
	 * @return A state containing the data.
	 */
	IClimateState create(CompoundTag compound);

	/**
	 * Creates a state based on the data in the given compound.
	 *
	 * @param compound The compound containing the data.
	 * @param mutable  Whether the state should be mutable.
	 * @return A state containing the data.
	 */
	IClimateState create(CompoundTag compound, boolean mutable);

	/**
	 * Writes the data of the given state to the given compound.
	 *
	 * @param compound The compound to write the data to.
	 * @param state    The state containing the data.
	 * @return The given compound.
	 */
	CompoundTag writeToNBT(CompoundTag compound, IClimateState state);

	/**
	 * Checks whether the given state is valid and returns the absent state if it is not.
	 */
	IClimateState checkState(IClimateState climateState);

	/**
	 * @return A state with values clamped between 0.0F and 2.0F.
	 */
	IClimateState clamp(IClimateState climateState);

	/**
	 * @return The absent climate state. Both values are Float.NaN.
	 */
	IClimateState absent();

	/**
	 * @return The minimal values of an immutable climate state.
	 */
	IClimateState min();

	/**
	 * @return The maximal values of an immutable climate state.
	 */
	IClimateState max();

	/**
	 * @return An immutable climate state where both humidity and temperature are zero.
	 */
	IClimateState zero();

	/**
	 * @return A mutable climate state where both humidity and temperature are zero.
	 */
	IClimateState mutableZero();
}