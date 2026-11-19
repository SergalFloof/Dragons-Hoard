package dragonshoard.binnie.genetics.integration.jei.incubator;

import dragonshoard.binnie.genetics.integration.jei.RecipeUids;

public class LarvaeIncubatorRecipeCategory extends IncubatorRecipeCategory {
	@Override
	public String getUid() {
		return RecipeUids.INCUBATOR_LARVAE;
	}

	@Override
	public String getTitle() {
		return "Larvae Incubation";
	}
}
