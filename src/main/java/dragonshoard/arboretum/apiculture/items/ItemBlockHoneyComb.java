package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.apiculture.blocks.BlockHoneyComb;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.arboretum.core.items.ItemBlockForestry;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemBlockHoneyComb extends ItemBlockForestry<BlockHoneyComb> implements IColoredItem {

	public ItemBlockHoneyComb(BlockHoneyComb block) {
		super(block);
	}

	@OnlyIn(Dist.CLIENT)
	@Override
	public int getColorFromItemstack(ItemStack stack, int tintIndex) {
		int meta = stack.getDamageValue();
		EnumHoneyComb honeyComb = EnumHoneyComb.get(getBlock().minMeta + meta);
		if (tintIndex == 1) {
			return honeyComb.primaryColor;
		} else {
			return honeyComb.secondaryColor;
		}
	}

}
