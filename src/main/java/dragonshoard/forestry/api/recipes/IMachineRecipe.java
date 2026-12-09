package dragonshoard.forestry.api.recipes;

import java.util.Collection;

public interface IMachineRecipe {

    Collection<Object> getInputs();

    Collection<Object> getOutputs();
}