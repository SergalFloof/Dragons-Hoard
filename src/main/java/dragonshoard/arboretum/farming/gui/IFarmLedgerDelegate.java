package dragonshoard.arboretum.farming.gui;

public interface IFarmLedgerDelegate {
	float getHydrationModifier();

	float getHydrationTempModifier();

	float getHydrationHumidModifier();

	float getHydrationRainfallModifier();

	double getDrought();
}
