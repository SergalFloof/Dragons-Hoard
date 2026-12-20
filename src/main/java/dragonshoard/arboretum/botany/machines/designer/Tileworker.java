package dragonshoard.arboretum.botany.machines.designer;


import dragonshoard.arboretum.api.design.IDesign;
import dragonshoard.arboretum.api.design.IDesignMaterial;
import dragonshoard.arboretum.api.design.IDesignSystem;
import dragonshoard.arboretum.api.design.IDesignerType;
import dragonshoard.arboretum.botany.ceramic.CeramicDesignSystem;
import dragonshoard.arboretum.design.DesignHelper;
import dragonshoard.arboretum.design.EnumDesign;
import dragonshoard.arboretum.design.blocks.BlockDesign;
import dragonshoard.arboretum.registration.BlockRegistration;
import dragonshoard.core.util.Translator;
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
	    return BlockRegistration.BOTANY_CERAMIC_PATTERN.get();
	}

	@Override
	public ItemStack getDisplayStack(final IDesign design) {
		return this.getBlock(this.getSystem().getDefaultMaterial(), this.getSystem().getDefaultMaterial2(), design);
	}

	@Override
	public String getMaterialTooltip() {
		return Translator.translateToLocal("botany.machine.designer.material.tile");
	}

	@Override
	public String getName() {
		return name;
	}
}
