package dragonshoard.arboretum.sorting;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.ILocatable;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.api.genetics.IFilterRegistry;
import dragonshoard.arboretum.api.genetics.IFilterRuleType;

import java.util.Collection;
import java.util.Collections;

public class DummyFilterRegistry implements IFilterRegistry {
	@Override
	public void registerFilter(IFilterRuleType rule) {
	}

	@Override
	public Collection<IFilterRuleType> getRules() {
		return Collections.emptySet();
	}

	@Override
	public IFilterRuleType getDefaultRule() {
		return DefaultFilterRuleType.CLOSED;
	}

	@Nullable
	@Override
	public IFilterRuleType getRule(String uid) {
		return null;
	}

	@Nullable
	@Override
	public IFilterRuleType getRule(int id) {
		return null;
	}

	@Override
	public IFilterLogic createLogic(ILocatable locatable, IFilterLogic.INetworkHandler networkHandler) {
		return FakeFilterLogic.INSTANCE;
	}

	@Override
	public int getId(IFilterRuleType rule) {
		return 0;
	}
}
