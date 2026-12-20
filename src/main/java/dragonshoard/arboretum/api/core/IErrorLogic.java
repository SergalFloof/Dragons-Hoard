package dragonshoard.arboretum.api.core;

import net.minecraft.network.FriendlyByteBuf;

/**
 * Keeps track of all the IErrorStates for an object.
 * Create a new IErrorLogic instance with
 * {@code ForestryAPI.errorStateRegistry.createErrorLogic()}.
 */
public interface IErrorLogic extends IErrorSource {

	/**
	 * Sets the error state when the condition is true, and unsets it when the
	 * condition is false.
	 *
	 * @return the condition.
	 */
	boolean setCondition(boolean condition, IErrorState errorState);

	/**
	 * @return {@code true} if the error state is active.
	 */
	boolean contains(IErrorState state);

	/**
	 * @return {@code true} if there are any active error states.
	 */
	boolean hasErrors();

	/**
	 * Sets all active error states to false.
	 */
	void clearErrors();

	/**
	 * Serializes error states for syncing from the server to the client.
	 */
	void writeData(FriendlyByteBuf data);

	/**
	 * Reads synchronized error states from the network.
	 */
	void readData(FriendlyByteBuf data);
}