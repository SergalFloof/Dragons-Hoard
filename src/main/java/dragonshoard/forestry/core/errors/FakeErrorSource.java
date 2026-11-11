package dragonshoard.forestry.core.errors;

import com.google.common.collect.ImmutableSet;

import dragonshoard.forestry.api.core.IErrorSource;
import dragonshoard.forestry.api.core.IErrorState;

public class FakeErrorSource implements IErrorSource {
	public static final FakeErrorSource instance = new FakeErrorSource();

	private FakeErrorSource() {

	}

	@Override
	public ImmutableSet<IErrorState> getErrorStates() {
		return ImmutableSet.of();
	}
}
