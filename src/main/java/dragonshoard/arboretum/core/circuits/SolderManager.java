package dragonshoard.arboretum.core.circuits;

import com.google.common.base.Preconditions;

import dragonshoard.arboretum.api.circuits.ICircuit;
import dragonshoard.arboretum.api.circuits.ICircuitLayout;
import dragonshoard.arboretum.api.circuits.ISolderManager;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.world.item.ItemStack;

public class SolderManager implements ISolderManager {
	private static final List<CircuitRecipe> recipes = new ArrayList<>();

	@Override
	public void addRecipe(ICircuitLayout layout, ItemStack resource, ICircuit circuit) {
		Preconditions.checkNotNull(layout, "layout may not be null");
		Preconditions.checkNotNull(resource, "resource may not be null");
		Preconditions.checkNotNull(circuit, "circuit may not be null");

		recipes.add(new CircuitRecipe(layout, resource, circuit));
	}

	public static Collection<CircuitRecipe> getRecipes() {
		return recipes;
	}

	@Nullable
	public static ICircuit getCircuit(ICircuitLayout layout, ItemStack resource) {
		CircuitRecipe circuitRecipe = getMatchingRecipe(layout, resource);
		if (circuitRecipe == null) {
			return null;
		}
		return circuitRecipe.getCircuit();
	}

	@Nullable
	public static CircuitRecipe getMatchingRecipe(@Nullable ICircuitLayout layout, ItemStack resource) {
		if (layout != null) {
			for (CircuitRecipe recipe : recipes) {
				if (recipe.matches(layout, resource)) {
					return recipe;
				}
			}
		}
		return null;
	}
}
