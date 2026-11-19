package dragonshoard.forestry.core.circuits;

import java.util.List;

import dragonshoard.forestry.api.circuits.ChipsetManager;
import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.core.utils.Translator;

public abstract class Circuit implements ICircuit {
	private final String uid;

	protected Circuit(String uid) {
		this.uid = uid;

		ChipsetManager.circuitRegistry.registerCircuit(this);
	}

	@Override
	public String getUID() {
		return "dragonshoard.forestry." + this.uid;
	}

	@Override
	public String getUnlocalizedName() {
		return "for.circuit." + this.uid;
	}

	@Override
	public void addTooltip(List<String> list) {
		list.add(getLocalizedName());

		int i = 1;
		while (true) {
			String unlocalizedDescription = getUnlocalizedName() + ".description." + i;
			String description = Translator.translateToLocal(unlocalizedDescription);
			if (description.endsWith(unlocalizedDescription)) {
				break;
			}
			list.add(" - " + description);
			i++;
		}
	}
}
