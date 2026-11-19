package dragonshoard.forestry.farming.compat;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.forestry.api.circuits.ICircuit;
import dragonshoard.forestry.api.farming.IFarmCircuit;
import dragonshoard.forestry.api.farming.IFarmLogic;
import dragonshoard.forestry.api.farming.IFarmProperties;
import dragonshoard.forestry.core.circuits.CircuitRecipe;
import dragonshoard.forestry.core.circuits.SolderManager;

public final class FarmingInfoRecipeMaker {

    private FarmingInfoRecipeMaker() {
    }

    public static List<FarmingInfoRecipeWrapper> getRecipes() {
        List<FarmingInfoRecipeWrapper> recipes = new ArrayList<>();

        for (CircuitRecipe circuitRecipe : SolderManager.getRecipes()) {
            ICircuit circuit = circuitRecipe.getCircuit();
            if (circuit instanceof IFarmCircuit farmCircuit) {
                IFarmLogic logic = farmCircuit.getFarmLogic();
                if (logic.isManual()) {
                    IFarmProperties properties = logic.getProperties();
                    recipes.add(new FarmingInfoRecipeWrapper(
                            circuitRecipe.getResource(),
                            properties,
                            circuit
                    ));
                }
            }
        }

        return recipes;
    }
}
