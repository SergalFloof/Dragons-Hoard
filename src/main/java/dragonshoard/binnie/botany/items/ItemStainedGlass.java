package dragonshoard.binnie.botany.items;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.core.block.ItemMetadata;
import dragonshoard.binnie.core.block.TileEntityMetadata;
import dragonshoard.forestry.core.items.IColoredItem;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemStainedGlass extends ItemMetadata implements IColoredItem {
	public ItemStainedGlass(Block block) {
		super(block);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public int getColorFromItemstack(ItemStack stack, int tintIndex) {
		EnumFlowerColor color = EnumFlowerColor.get(TileEntityMetadata.getItemDamage(stack));
		return color.getFlowerColorAllele().getColor(false);
	}
}
