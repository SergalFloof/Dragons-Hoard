package dragonshoard.arboretum.botany.items;


import dragonshoard.arboretum.core.items.IItemMiscProvider;
import dragonshoard.arboretum.registration.ItemRegistration;
import dragonshoard.core.util.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import java.util.List;
import java.util.Locale;

public enum CeramicItems implements IItemMiscProvider {
	MORTAR;

	private final String name;

	CeramicItems() {
		name = name().toLowerCase(Locale.ENGLISH);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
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
		ItemStack stack = new ItemStack(ItemRegistration.BOTANY_CERAMIC_MISC.get(), size);
	    stack.setDamageValue(ordinal());
	    return stack;
	}

	@Override
	public boolean isActive() {
		return true;
	}
}
