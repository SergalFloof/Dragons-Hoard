package dragonshoard.binnie.botany.api.genetics;

import dragonshoard.forestry.api.genetics.IAlleleInteger;

public interface IFlowerColor {
	int getColor(boolean dis);

	IAlleleInteger getAllele();

	int getID();

	String getColorName();
}
