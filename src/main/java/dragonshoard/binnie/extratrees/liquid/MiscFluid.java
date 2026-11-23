
package dragonshoard.binnie.extratrees.liquid;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumContainerType;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.alcohol.ICocktailLiquid;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.IFluidDefinition;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public enum MiscFluid implements IFluidDefinition, ICocktailLiquid {

    CarbonatedWater("water.carbonated", 13421823, 0.10000000149011612),
    TonicWater("water.tonic", 13421823, 0.10000000149011612),
    Cream("cream", 15395550, 2.0),
    GingerAle("gingerAle", 16777215, 0.6000000238418579),
    Coffee("coffee", 5910789, 0.30000001192092896),
    SugarSyrup("syrup.simple", 16120049, 0.10000000149011612),
    AgaveNectar("syrup.agave", 13598245, 0.699999988079071),
    GrenadineSyrup("syrup.grenadine", 16009573, 0.800000011920929);

    private final FluidType type;

    MiscFluid(
            final String ident,
            final int color,
            final double transparency
    ) {
        final ResourceLocation texture = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "blocks/liquids/liquid"
        );

        this.type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        ExtraTrees.instance.getModId(),
                        "MiscFluid",
                        this.name()
                ),
                color
        )
                .setTransparency(transparency)
                .setTextures(texture, texture)
                .setShowHandler(container ->
                        container == EnumContainerType.GLASS
                );
    }

    @Override
    public String toString() {
        return this.type.toString();
    }

    @Override
    public String getDisplayName() {
        return this.type.getDisplayName();
    }

    @Override
    public String getIdentifier() {
        return this.type.getIdentifier();
    }

    @Override
    public int getColor() {
        return this.type.getColor();
    }

    @Override
    public FluidStack get(final int amount) {
        return this.type.get(amount);
    }

    @Override
    public int getTransparency() {
        return this.type.getTransparency();
    }

    @Override
    public String getTooltip(final int ratio) {
        return ratio
                + " Part"
                + (ratio > 1 ? "s " : " ")
                + this.getDisplayName();
    }

    @Override
    public float getABV() {
        return 0.0F;
    }

    @Override
    public FluidType getType() {
        return this.type;
    }
}
