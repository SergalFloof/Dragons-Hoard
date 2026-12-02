
package dragonshoard.forestry.core.fluids;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.EnumContainerType;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public enum ExtraTreeLiquid implements ILiquidDefinition {

    Sap("sap", 12481858),
    Resin("resin", 13199360),
    Latex("latex", 14212041),
    Turpentine("turpentine", 7951162);

    private final FluidType type;

    ExtraTreeLiquid(String ident, int color) {
        ResourceLocation texture = new ResourceLocation(
                Constants.EXTRA_TREES_MOD_ID,
                "blocks/liquids/" + ident
        );

        this.type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        Constants.EXTRA_TREES_MOD_ID,
                        "ExtraTreeLiquid",
                        this.name()
                ),
                color
        )
                .setShowHandler(container ->
                        container == EnumContainerType.CAN
                                || container == EnumContainerType.CAPSULE
                )
                .setTransparency(255)
                .setTextures(texture, texture);
    }

    @Override
    public FluidStack get(int amount) {
        return type.get(amount);
    }

    @Override
    public FluidType getType() {
        return type;
    }
}
