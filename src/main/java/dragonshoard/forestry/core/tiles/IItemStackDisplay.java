package dragonshoard.forestry.core.tiles;

import net.minecraft.world.item.ItemStack;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public interface IItemStackDisplay {
	@SideOnly(Side.CLIENT)
	void handleItemStackForDisplay(ItemStack itemStack);
}
