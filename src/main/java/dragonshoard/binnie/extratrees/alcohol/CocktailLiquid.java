package dragonshoard.binnie.extratrees.alcohol;

import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.fluids.FluidType;
import net.minecraftforge.fluids.FluidStack;

public class CocktailLiquid implements ICocktailLiquid {
	private final FluidType definition;
	private final float abv;

	public CocktailLiquid(FluidType definition, float abv) {
		this.definition = definition;
		this.abv = abv;
	}

	@Override
	public FluidStack get(int amount) {
		return definition.get(amount);
	}

	@Override
	public String getDisplayName() {
		return definition.getDisplayName();
	}

	@Override
	public String getIdentifier() {
		return definition.getIdentifier();
	}

	@Override
	public int getColor() {
		return definition.getColor();
	}

	@Override
	public int getTransparency() {
		return definition.getTransparency();
	}

	@Override
	public String getTooltip(int ratio) {
		String unlocalized = "extratrees.cocktail.liquid.tooltip";
		if (ratio > 1) {
			unlocalized = "extratrees.cocktail.liquids.tooltip";
		}
		return Translator.translateToLocal(unlocalized, ratio, definition.getDisplayName());
	}

	@Override
	public float getABV() {
		return abv;
	}
}
