package dragonshoard.binnie.extratrees.items;

import dragonshoard.binnie.extratrees.modules.ModuleCore;
import dragonshoard.forestry.core.items.IItemMiscProvider;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

public enum ExtraTreeItems implements IItemMiscProvider {
	SAWDUST("sawdust"),
	Bark("bark"),
	PROVEN_GEAR("proven_gear"),
	WOOD_WAX("wood_wax"),
	YEAST("yeast"),
	LAGER_YEAST("yeast_lager"),
	GRAIN_WHEAT("grain_wheat"),
	GRAIN_BARLEY("grain_barley"),
	GRAIN_RYE("grain_rye"),
	GRAIN_CORN("grain_corn"),
	GRAIN_ROASTED("grain_roasted"),
	GLASS_FITTING("glass_fitting");

	private final String name;

	ExtraTreeItems(String name) {
		this.name = name;
	}

	@Override
	public String getModelPath() {
		return name;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(final List<String> tooltip) {
	}

	@Override
	public String getDisplayName(final ItemStack stack) {
		return Translator.translateToLocal("extratrees.item." + name + ".name");
	}

	@Override
	public boolean isActive() {
		return true;
	}

	@Override
	public ItemStack get(final int i) {
		return new ItemStack(ModuleCore.itemMisc, i, this.ordinal());
	}
}
