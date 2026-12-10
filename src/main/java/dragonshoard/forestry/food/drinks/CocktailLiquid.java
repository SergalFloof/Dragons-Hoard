
package dragonshoard.forestry.food.drinks;

import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.utils.Translator;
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
        String translationKey = ratio > 1
                ? "dragonshoard.forestry.cocktail.liquids.tooltip"
                : "dragonshoard.forestry.cocktail.liquid.tooltip";

        return Translator.translateToLocalFormatted(
                translationKey,
                ratio,
                definition.getDisplayName()
        );
    }

    @Override
    public float getABV() {
        return abv;
    }
}
