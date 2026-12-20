package dragonshoard.arboretum.api.circuits;

public interface ICircuitLayout {

	/**
	 * unique ID for this circuit layout
	 */
	String getUID();

	/**
	 * localized name for this circuit layout
	 */
	String getName();

	/**
	 * localized string for how this circuit layout is used
	 */
	String getUsage();

	/**
	 * Specifies where a circuit layout is used.
	 */
	ICircuitSocketType getSocketType();

}
