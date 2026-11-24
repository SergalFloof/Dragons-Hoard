package dragonshoard.binnie.extrabees.utils;

import java.util.Locale;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.forestry.api.apiculture.IBeeRoot;
import dragonshoard.forestry.apiculture.genetics.BeeDefinition;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.registries.ForgeRegistries;

public class Utils {

    public static IBeeRoot getBeeRoot() {
        return BeeManager.beeRoot;
    }

    public static IAlleleBeeSpecies getSpecies(BeeDefinition species) {
        return species.getGenome().getPrimary();
    }

    @Nullable
    public static FluidStack getFluidFromName(String name, int amount) {
        ResourceLocation key = ResourceLocation.tryParse(
                name.toLowerCase(Locale.ROOT)
        );

        if (key == null) {
            return null;
        }

        var fluid = ForgeRegistries.FLUIDS.getValue(key);

        return fluid == null ? null : new FluidStack(fluid, amount);
    }
}