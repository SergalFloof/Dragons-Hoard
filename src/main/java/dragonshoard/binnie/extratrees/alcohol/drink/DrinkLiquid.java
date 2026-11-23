
package dragonshoard.binnie.extratrees.alcohol.drink;

import javax.annotation.Nullable;

import dragonshoard.binnie.core.Binnie;
import dragonshoard.forestry.core.fluids.IDrinkLiquid;
import net.minecraftforge.fluids.FluidStack;

public class DrinkLiquid implements IDrinkLiquid {

    private final String name;
    private final int colour;
    private final float transparency;
    private final float abv;
    private final String identifier;

    public DrinkLiquid(
            String name,
            int colour,
            float transparency,
            float abv,
            String identifier
    ) {
        this.name = name;
        this.colour = colour;
        this.transparency = transparency;
        this.abv = abv;
        this.identifier = identifier;
    }

    @Override
    public boolean isConsumable() {
        return true;
    }

    @Override
    public int getColour() {
        return colour;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getTransparency() {
        return transparency;
    }

    @Override
    public String getIdentifier() {
        return identifier;
    }

    @Override
    public float getABV() {
        return abv;
    }

    @Override
    @Nullable
    public FluidStack get(int amount) {
        return Binnie.LIQUID.getFluidStack(identifier, amount);
    }
}
