
package dragonshoard.forestry.food.drinks;

import javax.annotation.Nullable;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.fluids.IDrinkLiquid;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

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
        // Drink liquids are registered during mod initialization, before the
        // client language resources are guaranteed to be loaded. Resolve
        // translation keys here, when the item name is actually requested.
        return Translator.translateToLocal(name);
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
        ResourceLocation fluidId;

        if ("water".equals(this.identifier)) {
            fluidId = new ResourceLocation("minecraft", "water");
        } else if (this.identifier.contains(":")) {
            fluidId = ResourceLocation.tryParse(this.identifier);
        } else {
            fluidId = new ResourceLocation(
                    Constants.MOD_ID,
                    this.identifier
            );
        }

        if (fluidId == null) {
            return null;
        }

        var fluid = ForgeRegistries.FLUIDS.getValue(fluidId);

        if (fluid == null || fluid == Fluids.EMPTY) {
            return null;
        }

        return new FluidStack(fluid, amount);
    }
}
