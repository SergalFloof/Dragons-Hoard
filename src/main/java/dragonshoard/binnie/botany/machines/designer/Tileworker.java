package dragonshoard.binnie.botany.machines.designer;

import dragonshoard.binnie.botany.ceramic.CeramicDesignSystem;
import dragonshoard.binnie.botany.modules.ModuleCeramic;
import dragonshoard.binnie.botany.registration.BotanyBlockRegistration;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.binnie.design.DesignHelper;
import dragonshoard.binnie.design.EnumDesign;
import dragonshoard.binnie.design.api.IDesign;
import dragonshoard.binnie.design.api.IDesignMaterial;
import dragonshoard.binnie.design.api.IDesignSystem;
import dragonshoard.binnie.design.api.IDesignerType;
import dragonshoard.binnie.design.blocks.BlockDesign;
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
