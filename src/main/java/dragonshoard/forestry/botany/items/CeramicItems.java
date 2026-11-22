package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.botany.registration.BotanyItemRegistration;
import dragonshoard.forestry.core.items.IItemMiscProvider;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;
import java.util.Locale;

public enum CeramicItems implements IItemMiscProvider {
	MORTAR;

	private final String name;

	CeramicItems() {
		name = name().toLowerCase(Locale.ENGLISH);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(List<String> tooltip) {
		// ignored
	}

	@Override
	public String getDisplayName(ItemStack stack) {
		return Translator.translateToLocal("item.botany." + name + ".name");
	}

	@Override
	public String getModelPath() {
		return name;
	}

	@Override
	public ItemStack get(int size) {
	    ItemStack stack = new ItemStack(BotanyItemRegistration.CERAMIC_MISC.get(), size);
	    stack.setDamageValue(ordinal());
	    return stack;
	}

	@Override
	public boolean isActive() {
		return true;
	}
}
