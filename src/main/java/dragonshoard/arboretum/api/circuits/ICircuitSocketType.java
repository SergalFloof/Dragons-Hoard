package dragonshoard.arboretum.api.circuits;

/**
 * Specifies where a circuit layout can be used. (i.e. farm, machine, engine, etc)
 * See CircuitSocketType for Forestry's uses.
 */
public interface ICircuitSocketType {
	/**
	 * unique identifier for this socket type
	 */
	String getUid();

	/**
	 * comparison using uid
	 */
	boolean equals(ICircuitSocketType socketType);
}
