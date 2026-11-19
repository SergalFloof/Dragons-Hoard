package dragonshoard.binnie.extrabees.items;

import dragonshoard.binnie.extrabees.items.types.EnumPropolis;
import dragonshoard.forestry.api.core.Tabs;
import dragonshoard.forestry.core.items.IColoredItem;
import net.minecraft.item.ItemStack;

public class ItemPropolis extends ItemProduct<EnumPropolis> implements IColoredItem {

	public ItemPropolis() {
		super(EnumPropolis.values());
		this.setCreativeTab(Tabs.tabApiculture);
		this.setTranslationKey("propolis");
		setRegistryName("propolis");
	}

	@Override
	public int getColorFromItemstack(final ItemStack itemStack, final int tintIndex) {
		EnumPropolis type = EnumPropolis.get(itemStack);
		return type.getSpriteColour(tintIndex);
	}
}
