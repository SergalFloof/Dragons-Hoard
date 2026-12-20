package dragonshoard.arboretum.api.botany.genetics;

import dragonshoard.arboretum.api.genetics.IAlleleInteger;

public interface IFlowerColor {
	int getColor(boolean dis);

	IAlleleInteger getAllele();

	int getID();

	String getColorName();
}
