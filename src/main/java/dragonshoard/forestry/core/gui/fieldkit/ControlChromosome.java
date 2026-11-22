package dragonshoard.forestry.core.gui.fieldkit;

import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.genetics.IFieldKitPlugin;
import dragonshoard.forestry.api.core.gui.IPoint;
import dragonshoard.forestry.api.core.gui.ITexture;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.CraftGUI;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.controls.core.IControlValue;
import dragonshoard.forestry.core.gui.geometry.Point;
import com.google.common.base.Preconditions;
import dragonshoard.forestry.api.genetics.IChromosomeType;
import dragonshoard.forestry.api.genetics.ISpeciesRoot;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.Map;

public class ControlChromosome extends Control implements IControlValue<IChromosomeType> {
	@Nullable
	private IChromosomeType chromo;
	@Nullable
	private IBreedingSystem breedingSystem;

	public ControlChromosome(IWidget parent, int x, int y) {
		super(parent, x, y, 96, 96);
	}

	public ISpeciesRoot getRoot() {
		Preconditions.checkState(breedingSystem != null, "root has not been set");
		return breedingSystem.getSpeciesRoot();
	}

	public void setSystem(@Nullable IBreedingSystem breedingSystem) {
		if (this.breedingSystem != breedingSystem) {
			this.breedingSystem = breedingSystem;
			deleteAllChildren();

			if (breedingSystem != null) {
				IFieldKitPlugin fieldKitPlugin = breedingSystem.getFieldKitPlugin();
				fieldKitPlugin.getChromosomePickerPositions();

				for (Map.Entry<IChromosomeType, IPoint> entry : fieldKitPlugin.getChromosomePickerPositions().entrySet()) {
					IChromosomeType chromosomeType = entry.getKey();
					IPoint position = entry.getValue();
					new ControlChromoPicker(this, position.xPos(), position.yPos(), chromosomeType);
				}
			}
		}
	}

	@Override
	public IChromosomeType getValue() {
		return chromo;
	}

	@Override
	public void setValue(IChromosomeType value) {
		chromo = value;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void onRenderBackground(int guiWidth, int guiHeight) {
		if (breedingSystem == null) {
			return;
		}
		super.onRenderBackground(guiWidth, guiHeight);
		ITexture texture = getTypeTexture();
		CraftGUI.RENDER.texture(texture, Point.ZERO);
	}

	@Nullable
	private ITexture getTypeTexture() {
		if (breedingSystem == null) {
			return null;
		}
		IFieldKitPlugin fieldKitPlugin = breedingSystem.getFieldKitPlugin();
		return fieldKitPlugin.getTypeTexture();
	}
	
	public IBreedingSystem getSystem() {
	    Preconditions.checkState(
	            this.breedingSystem != null,
	            "breeding system has not been set"
	    );
	    return this.breedingSystem;
	}
}
