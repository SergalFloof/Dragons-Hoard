package dragonshoard.arboretum.api.design;

import net.minecraft.world.item.ItemStack;

public interface IDesignerType {
	IDesignSystem getSystem();

	ItemStack getBlock(IDesignMaterial type1, IDesignMaterial type2, IDesign design);

	String getMaterialTooltip();

	ItemStack getDisplayStack(final IDesign design);

	String getName();
}
