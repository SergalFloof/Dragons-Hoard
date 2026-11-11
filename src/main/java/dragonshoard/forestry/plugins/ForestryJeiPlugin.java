package dragonshoard.forestry.plugins;

import java.util.List;

import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.blocks.BlockRegistryCore;
import dragonshoard.forestry.core.items.ItemRegistryCore;
//import forestry.core.utils.JeiUtil;
import dragonshoard.forestry.modules.ModuleManager;
/*
import mezz.jei.api.IJeiHelpers;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.IModRegistry;
import mezz.jei.api.JEIPlugin;
import mezz.jei.api.ingredients.IIngredientBlacklist;

@JEIPlugin
@SuppressWarnings("unused")
public class ForestryJeiPlugin implements IModPlugin {
	@Override
	public void register(IModRegistry registry) {
		IJeiHelpers jeiHelpers = registry.getJeiHelpers();
		IIngredientBlacklist ingredientBlacklist = jeiHelpers.getIngredientBlacklist();
		List<ItemStack> hiddenItems = ModuleManager.getInternalHandler().getHiddenItems();
		for (ItemStack hiddenItem : hiddenItems) {
			ingredientBlacklist.addIngredientToBlacklist(hiddenItem);
		}

		ItemRegistryCore items = ModuleCore.getItems();

		JeiUtil.addDescription(registry,
			items.solderingIron,
			items.circuitboards,
			items.tubes,
			items.pipette,
			items.kitPickaxe,
			items.kitShovel,
			items.fertilizerCompound
		);

		BlockRegistryCore blocks = ModuleCore.getBlocks();

		JeiUtil.addDescription(registry,
			blocks.analyzer,
			blocks.bogEarth,
			blocks.escritoire,
			blocks.humus
		);
	}
}*/
