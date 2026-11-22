package dragonshoard.forestry.genetics.machine.incubator;

import dragonshoard.binnie.core.Mods;
import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.core.machines.MachineUtil;
import dragonshoard.forestry.genetics.item.GeneticLiquid;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

public class IncubatorRecipeLarvae extends IncubatorRecipe {
	public IncubatorRecipeLarvae(ItemStack beeLarvaeWildcard) {
		super(beeLarvaeWildcard, GeneticLiquid.GrowthMedium.get(50), null, 1.0f, 0.05f);
	}

	@Override
	public ItemStack getOutputStack(final MachineUtil machine) {
		final ItemStack larvae = machine.getStack(Incubator.SLOT_INCUBATOR);
		final IBee bee = BeeManager.beeRoot.getMember(larvae);
		if (bee == null) {
			return ItemStack.EMPTY;
		}
		return BeeManager.beeRoot.getMemberStack(bee, EnumBeeType.DRONE);
	}

	@Override
	public ItemStack getExpectedOutput() {
		return Mods.dragonshoard.forestry.stack("bee_drone_ge", 1, OreDictionary.WILDCARD_VALUE);
	}
}
