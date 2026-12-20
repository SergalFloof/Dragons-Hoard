package dragonshoard.arboretum.api.core.genetics;

import java.util.Map;

import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.genetics.IChromosomeType;

public interface IFieldKitPlugin {
	Map<IChromosomeType, IPoint> getChromosomePickerPositions();

	ITexture getTypeTexture();
}
