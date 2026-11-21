package dragonshoard.binnie.extratrees.items;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.binnie.core.liquid.FluidContainerType;
import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.forestry.core.fluids.FluidType;
import dragonshoard.forestry.core.fluids.ILiquidDefinition;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.FluidStack;

public enum ExtraTreeLiquid implements ILiquidDefinition {
	Sap("sap", 12481858),
	Resin("resin", 13199360),
	Latex("latex", 14212041),
	Turpentine("turpentine", 7951162);

	private final FluidType type;

	ExtraTreeLiquid(final String ident, final int color) {
		type = new FluidType(ident, String.format("%s.fluid.%s.%s", ExtraTrees.instance.getModId(), "ExtraTreeLiquid", this.name()), color)
			.setShowHandler((type) -> type == FluidContainerType.CAN || type == FluidContainerType.CAPSULE)
			.setTransparency(255)
			.setTextures(new ResourceLocation(Constants.EXTRA_TREES_MOD_ID, "blocks/liquids/" + ident));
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
