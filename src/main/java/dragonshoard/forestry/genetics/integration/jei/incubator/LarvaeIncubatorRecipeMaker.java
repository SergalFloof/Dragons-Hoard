package dragonshoard.forestry.genetics.integration.jei.incubator;

import dragonshoard.forestry.api.apiculture.BeeManager;
import dragonshoard.forestry.api.apiculture.EnumBeeType;
import dragonshoard.forestry.api.apiculture.IBee;
import dragonshoard.forestry.genetics.integration.jei.GeneticsJeiPlugin;
import dragonshoard.forestry.genetics.machine.incubator.IncubatorRecipe;
import dragonshoard.forestry.genetics.machine.incubator.IncubatorRecipeLarvae;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class LarvaeIncubatorRecipeMaker {
	public static List<LarvaeIncubatorRecipeWrapper> create(@Nullable IncubatorRecipeLarvae recipeLarvae) {
		if (recipeLarvae == null) {
			return Collections.emptyList();
		}

		List<LarvaeIncubatorRecipeWrapper> recipes = new ArrayList<>();

		ItemStack inputStack = recipeLarvae.getInputStack();
		List<ItemStack> subtypes = GeneticsJeiPlugin.jeiHelpers.getStackHelper().getSubtypes(inputStack);
		for (ItemStack larvae : subtypes) {
			IncubatorRecipe recipe = new IncubatorRecipe(larvae, recipeLarvae.getInput(), recipeLarvae.getOutput(), recipeLarvae.getLossChance(), recipeLarvae.getChance());
			final IBee bee = BeeManager.beeRoot.getMember(larvae);
			if (bee != null) {
				ItemStack drone = BeeManager.beeRoot.getMemberStack(bee, EnumBeeType.DRONE);
				recipe.setOutputStack(drone);
				recipes.add(new LarvaeIncubatorRecipeWrapper(recipe));
			}
		}

		return recipes;
	}
}
