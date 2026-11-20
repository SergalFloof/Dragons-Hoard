package dragonshoard.forestry.api.botany.genetics;

import dragonshoard.forestry.api.genetics.IAlleleInteger;

public interface IFlowerColor {
	int getColor(boolean dis);

	IAlleleInteger getAllele();

	int getID();

	String getColorName();
}
