
package dragonshoard.arboretum.genetics.item;

import dragonshoard.arboretum.core.fluids.FluidType;
import dragonshoard.arboretum.core.fluids.IFluidDefinition;
import dragonshoard.arboretum.core.items.EnumContainerType;
import dragonshoard.arboretum.genetics.Genetics;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.fluids.FluidStack;

public enum GeneticLiquid implements IFluidDefinition {

    GrowthMedium("growth.medium", 15460533),
    Bacteria("bacteria", 14203521),
    BacteriaPoly("bacteria.poly", 11443396),
    RawDNA("dna.raw", 15089129),
    BacteriaVector("bacteria.vector", 15960958);

    private final FluidType type;

    GeneticLiquid(final String ident, final int color) {
        ResourceLocation texture = new ResourceLocation(
                Genetics.instance.getModId(),
                "block/liquids/" + ident.replace(".", "_")
        );

        type = new FluidType(
                ident,
                String.format(
                        "%s.fluid.%s.%s",
                        Genetics.instance.getModId(),
                        "GeneticLiquid",
                        name()
                ),
                color
        )
                .setTextures(texture, texture)
                .setColor(16777215)
                .setContainerColor(color)
                .setPlaceHandler(container ->
                        ordinal() == 0 || container == EnumContainerType.CYLINDER
                )
                .setShowHandler(container ->
                        container == EnumContainerType.CYLINDER
                );
    }

    @Override
    public String toString() {
        return type.toString();
    }

    @Override
    public FluidStack get(final int amount) {
        return type.get(amount);
    }

    @Override
    public FluidType getType() {
        return type;
    }
}
