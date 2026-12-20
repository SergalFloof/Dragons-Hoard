package dragonshoard.arboretum.api.circuits;

import java.util.List;

import net.minecraft.client.resources.language.I18n;

public interface ICircuit {
	String getUID();

	String getUnlocalizedName();

	default String getLocalizedName() {
		return I18n.get(getUnlocalizedName());
	}

	boolean isCircuitable(Object tile);

	void onInsertion(int slot, Object tile);

	void onLoad(int slot, Object tile);

	void onRemoval(int slot, Object tile);

	void onTick(int slot, Object tile);

	void addTooltip(List<String> list);
}