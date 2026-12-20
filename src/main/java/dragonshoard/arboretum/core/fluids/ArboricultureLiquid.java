
package dragonshoard.arboretum.core.fluids;

import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.EnumContainerType;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public enum ArboricultureLiquid implements ILiquidDefinition {

    Sap("sap", 12481858),
    Resin("resin", 13199360),
    Latex("latex", 14212041),
    Turpentine("turpentine", 7951162);

    private final FluidType type;

    ArboricultureLiquid(String ident, int color) {
        ResourceLocation texture = new ResourceLocation(
                Constants.ASSETS,
                "block/liquids/blank"
        );

        this.type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        "dragonshoard.arboretum",
                        "ArboricultureLiquid",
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
