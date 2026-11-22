package dragonshoard.forestry.design.items;

import dragonshoard.forestry.core.blocks.ItemMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.design.DesignHelper;
import dragonshoard.forestry.design.blocks.BlockDesign;
import dragonshoard.forestry.design.blocks.DesignBlock;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

public class ItemDesign extends ItemMetadata implements IColoredItem {

	public ItemDesign(BlockDesign block) {
		super(block);
	}

	@SideOnly(Side.CLIENT)
	@Override
	public int getColorFromItemstack(ItemStack stack, int tintIndex) {
		DesignBlock block = DesignHelper.getDesignBlock(((BlockDesign) this.block).getDesignSystem(), TileEntityMetadata.getItemDamage(stack));
		if (tintIndex > 0) {
			return block.getSecondaryColour();
		}
		return block.getPrimaryColour();
	}
}
