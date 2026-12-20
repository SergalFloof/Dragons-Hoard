package dragonshoard.arboretum.api.core;

import javax.annotation.Nullable;
import java.util.Set;

public interface IErrorStateRegistry {
	void registerErrorState(IErrorState state);

	void addAlias(IErrorState state, String name);

	@Nullable
	IErrorState getErrorState(short id);

	IErrorState getErrorState(String name);

	Set<IErrorState> getErrorStates();

	IErrorLogic createErrorLogic();
}
