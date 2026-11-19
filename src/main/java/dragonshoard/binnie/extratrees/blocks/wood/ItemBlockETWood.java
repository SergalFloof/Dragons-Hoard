package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.items.ItemBlockWood;
import net.minecraft.block.Block;
import net.minecraft.item.ItemStack;

public class ItemBlockETWood<V extends Block & IWoodTyped> extends ItemBlockWood<V> {

	public ItemBlockETWood(V block) {
		super(block);
		setRegistryName(block.getRegistryName());
	}

	@Override
	public String getItemStackDisplayName(ItemStack itemstack) {
		IWoodTyped wood = getBlock();
		int meta = itemstack.getMetadata();
		IWoodType woodType = wood.getWoodType(meta);
		return WoodManager.getDisplayName(wood, woodType);
	}
}
