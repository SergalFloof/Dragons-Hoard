package dragonshoard.binnie.design.items;

import dragonshoard.binnie.design.DesignHelper;
import dragonshoard.binnie.design.blocks.BlockDesign;
import dragonshoard.binnie.design.blocks.DesignBlock;
import dragonshoard.forestry.core.blocks.ItemMetadata;
import dragonshoard.forestry.core.blocks.TileEntityMetadata;
import dragonshoard.forestry.core.items.IColoredItem;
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
