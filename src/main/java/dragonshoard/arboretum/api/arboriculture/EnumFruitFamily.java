package dragonshoard.arboretum.api.arboriculture;

import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IFruitFamily;
import net.minecraft.client.resources.language.I18n;

public enum EnumFruitFamily implements IFruitFamily {
    PRUNES("prunes", "Prunus domestica"),
    POMES("pomes", "Pomum"),
    JUNGLE("jungle", "Tropicus"),
    NUTS("nuts", "Nux"),
    BERRY("berry", "berri"),
    CITRUS("citrus", "citrus"),
    NONE("none", "None");

	private final String uid;
	private final String scientific;

	EnumFruitFamily(String uid, String scientific) {
		this.uid = uid;
		this.scientific = scientific;
		AlleleManager.alleleRegistry.registerFruitFamily(this);
	}

	@Override
	public String getUID() {
		return "dragonshoard.arboretum." + uid;
	}

	@Override
	public String getScientific() {
		return this.scientific;
	}

	@Override
	public String getName() {
		return I18n.get("for.family." + uid);
	}

	@Override
	public String getDescription() {
		return I18n.get("for.family." + uid + ".description");
	}
}