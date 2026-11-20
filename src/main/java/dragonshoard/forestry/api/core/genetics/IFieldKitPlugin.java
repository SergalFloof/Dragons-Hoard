package dragonshoard.forestry.api.core.genetics;

import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.ITexture;
import dragonshoard.forestry.api.genetics.IChromosomeType;

import java.util.Map;

public interface IFieldKitPlugin {
	Map<IChromosomeType, IPoint> getChromosomePickerPositions();

	ITexture getTypeTexture();
}
