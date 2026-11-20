package dragonshoard.forestry.botany.machines.designer;


import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.design.DesignHelper;
import dragonshoard.binnie.design.EnumDesign;
import dragonshoard.binnie.design.blocks.BlockDesign;
import dragonshoard.forestry.api.design.IDesign;
import dragonshoard.forestry.api.design.IDesignMaterial;
import dragonshoard.forestry.api.design.IDesignSystem;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.botany.ceramic.CeramicDesignSystem;
import dragonshoard.forestry.botany.registration.BotanyBlockRegistration;
import net.minecraft.world.item.ItemStack;

public class Tileworker implements IDesignerType {
	private static final String name = "tileworker";

	@Override
	public IDesignSystem getSystem() {
		return CeramicDesignSystem.instance;
	}

	@Override
	public ItemStack getBlock(final IDesignMaterial type1, IDesignMaterial type2, final IDesign design) {
		int stackSize = 2;
		if (design == EnumDesign.Blank) {
			type2 = type1;
			stackSize = 1;
		}
		final ItemStack stack = DesignHelper.getItemStack(this.getBlock(), type1, type2, design);
		stack.setCount(stackSize);
		return stack;
	}

	private BlockDesign getBlock() {
	    return BotanyBlockRegistration.CERAMIC_PATTERN.get();
	}

	@Override
	public ItemStack getDisplayStack(final IDesign design) {
		return this.getBlock(this.getSystem().getDefaultMaterial(), this.getSystem().getDefaultMaterial2(), design);
	}

	@Override
	public String getMaterialTooltip() {
		return I18N.localise("botany.machine.designer.material.tile");
	}

	@Override
	public String getName() {
		return name;
	}
}
