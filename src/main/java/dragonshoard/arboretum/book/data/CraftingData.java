package dragonshoard.arboretum.book.data;

import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class CraftingData {
	/**
	 * The {@link ResourceLocation}s of the recipes of this crafting data.
	 */
	public ResourceLocation[] locations = new ResourceLocation[0];
	/**
	 * The result stack of the recipes of this crafting data.
	 */
	public ItemStack stack = ItemStack.EMPTY;
	/**
	 * The result stacks of the recipes of this crafting data.
	 */
	public ItemStack[] stacks = new ItemStack[0];
}
