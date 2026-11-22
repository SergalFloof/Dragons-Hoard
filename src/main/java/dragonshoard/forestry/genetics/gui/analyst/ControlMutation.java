package dragonshoard.forestry.genetics.gui.analyst;


import dragonshoard.forestry.api.core.genetics.IBreedingSystem;
import dragonshoard.forestry.api.core.gui.IWidget;
import dragonshoard.forestry.core.gui.controls.core.Control;
import dragonshoard.forestry.core.gui.geometry.Point;
import dragonshoard.forestry.core.gui.minecraft.EnumColor;
import dragonshoard.forestry.core.render.ForestrySprite;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IMutation;
import dragonshoard.forestry.core.gui.renderer.RenderUtil;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public abstract class ControlMutation extends Control {
	protected final IMutation mutation;
	protected final float specificChance;
	protected final IBreedingSystem system;
	protected final IAlleleSpecies firstSpecies;
	protected final IAlleleSpecies secondSpecies;

	protected ControlMutation(IWidget parent, int x, int y, IMutation mutation, float specificChance, IBreedingSystem system, IAlleleSpecies firstSpecies, IAlleleSpecies secondSpecies) {
		super(parent, x, y, 44, 16);
		this.mutation = mutation;
		this.specificChance = specificChance;
		this.system = system;
		this.firstSpecies = firstSpecies;
		this.secondSpecies = secondSpecies;
	}

	protected EnumColor getMutationColour(float percent) {
		if (percent >= 20.0f) {
			return EnumColor.DARK_GREEN;
		}
		if (percent >= 15.0f) {
			return EnumColor.GREEN;
		}
		if (percent >= 10.0f) {
			return EnumColor.YELLOW;
		}
		if (percent >= 5.0f) {
			return EnumColor.GOLD;
		}
		if (percent > 0.0f) {
			return EnumColor.RED;
		}
		return EnumColor.DARK_RED;
	}

	@SideOnly(Side.CLIENT)
	protected void drawSprite(ForestrySprite sprite) {
		RenderUtil.drawSprite(new Point(14, 0), sprite.getSprite());
	}
}
