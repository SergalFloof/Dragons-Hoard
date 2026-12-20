package dragonshoard.arboretum.core.fluids;

import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

import javax.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Locale;

public class DrinkManager {

    private static final Map<String, IDrinkLiquid> DRINK_LIQUIDS = new HashMap<>();

    @Nullable
    public static IDrinkLiquid getLiquid(final String id) {
        return DRINK_LIQUIDS.get(id.toLowerCase(Locale.ROOT));
    }

    public static void registerDrinkLiquid(final IDrinkLiquid liquid) {
        DRINK_LIQUIDS.put(liquid.getIdentifier().toLowerCase(Locale.ROOT), liquid);
    }

    @Nullable
    public static IDrinkLiquid getLiquid(final Fluid fluid) {
        return getLiquid(fluid.getFluidType().toString());
    }

    @Nullable
    public static IDrinkLiquid getLiquid(final FluidStack fluid) {
        return getLiquid(fluid.getFluid());
    }
}