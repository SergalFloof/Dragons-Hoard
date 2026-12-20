package dragonshoard.arboretum.api.core;

import com.google.common.collect.ImmutableSet;

public interface IErrorSource {
	/**
	 * @return the active error states. An empty Set indicates no errors.
	 */
	ImmutableSet<IErrorState> getErrorStates();
}
