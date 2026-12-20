package dragonshoard.arboretum.core.gui.fieldkit;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.core.genetics.IBreedingSystem;
import dragonshoard.arboretum.api.core.genetics.IFieldKitPlugin;
import dragonshoard.arboretum.api.core.gui.IPoint;
import dragonshoard.arboretum.api.core.gui.ITexture;
import dragonshoard.arboretum.api.core.gui.IWidget;
import dragonshoard.arboretum.api.genetics.IChromosomeType;
import dragonshoard.arboretum.api.genetics.ISpeciesRoot;
import dragonshoard.arboretum.core.gui.CraftGUI;
import dragonshoard.arboretum.core.gui.controls.core.Control;
import dragonshoard.arboretum.core.gui.controls.core.IControlValue;
import dragonshoard.arboretum.core.gui.geometry.Point;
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
