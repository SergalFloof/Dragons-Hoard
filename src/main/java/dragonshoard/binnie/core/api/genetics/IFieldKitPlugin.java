package dragonshoard.binnie.core.api.genetics;

import dragonshoard.binnie.core.api.gui.IPoint;
import dragonshoard.binnie.core.api.gui.ITexture;
import dragonshoard.forestry.api.genetics.IChromosomeType;

import java.util.Map;

public interface IFieldKitPlugin {
	Map<IChromosomeType, IPoint> getChromosomePickerPositions();

	ITexture getTypeTexture();
}
