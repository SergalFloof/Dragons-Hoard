package dragonshoard.arboretum.farming.compat;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.farming.IFarmCircuit;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.farming.IFarmProperties;
import dragonshoard.arboretum.core.circuits.CircuitRecipe;
import dragonshoard.arboretum.core.circuits.SolderManager;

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
