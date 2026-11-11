
package dragonshoard.forestry.database;

import java.util.LinkedList;
import java.util.List;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.ModuleCore;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.ItemFruit;
import dragonshoard.forestry.core.items.ItemRegistryCore;
import dragonshoard.forestry.core.network.IPacketRegistry;
import dragonshoard.forestry.core.recipes.RecipeUtil;
import dragonshoard.forestry.core.utils.OreDictUtil;
import dragonshoard.forestry.database.network.PacketRegistryDatabase;
import dragonshoard.forestry.lepidopterology.ModuleLepidopterology;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;
import dragonshoard.forestry.modules.ModuleHelper;
import dragonshoard.forestry.registration.BlockRegistration;
import dragonshoard.forestry.registration.ItemRegistration;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.DATABASE,
        name = "Database",
        author = "Nedelosk",
        url = Constants.URL,
        unlocalizedDescription = "for.module.database.description"
)
public class ModuleDatabase extends BlankForestryModule {

    @Override
    public void registerRecipes() {
        List<Object> possibleChests = new LinkedList<>();
        List<Object> possibleSpecial = new LinkedList<>();

        if (ModuleHelper.isEnabled(ForestryModuleUids.APICULTURE)) {
            possibleChests.add(
                    new ItemStack(BlockRegistration.BEE_CHEST.get())
            );

            possibleSpecial.add(
                    new ItemStack(ItemRegistration.ROYAL_JELLY.get())
            );
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.ARBORICULTURE)) {
            possibleChests.add(
                    new ItemStack(BlockRegistration.TREE_CHEST.get())
            );

            possibleSpecial.add(ItemFruit.EnumFruit.PLUM.getStack());
        }

        if (ModuleHelper.isEnabled(ForestryModuleUids.LEPIDOPTEROLOGY)) {
        	possibleChests.add(
        	        new ItemStack(
        	                BlockRegistration.BUTTERFLY_CHEST.get()
        	        )
        	);
        }

        if (possibleChests.size() == 1) {
            addRecipe(
                    possibleSpecial,
                    OreDictUtil.CHEST_WOOD,
                    possibleChests.get(0)
            );
        }

        if (possibleSpecial.isEmpty()) {
            possibleSpecial.add(OreDictUtil.CHEST_WOOD);
        }

        if (possibleChests.isEmpty()) {
            addRecipe(
                    possibleSpecial,
                    OreDictUtil.CHEST_WOOD,
                    OreDictUtil.CHEST_WOOD
            );
        } else {
            for (int firstChest = 0;
                    firstChest < possibleChests.size();
                    firstChest++) {

                for (int secondChest = 0;
                        secondChest < possibleChests.size();
                        secondChest++) {

                    if (secondChest != firstChest) {
                        addRecipe(
                                possibleSpecial,
                                possibleChests.get(firstChest),
                                possibleChests.get(secondChest)
                        );
                    }
                }
            }
        }
    }

    private void addRecipe(
            List<Object> possibleSpecial,
            Object firstChest,
            Object secondChest) {

        ItemRegistryCore coreItems = ModuleCore.getItems();

        for (Object special : possibleSpecial) {
            RecipeUtil.addRecipe(
                    "database_"
                            + getIngredientName(firstChest)
                            + "_"
                            + getIngredientName(secondChest)
                            + "_"
                            + getIngredientName(special),

                    new ItemStack(BlockRegistration.DATABASE.get()),

                    "I#I",
                    "FYS",
                    "WCW",

                    '#', coreItems.portableAlyzer,
                    'I', "ingotBronze",
                    'W', "plankWood",
                    'C', special,
                    'Y', coreItems.sturdyCasing,
                    'F', firstChest,
                    'S', secondChest
            );
        }
    }

    private String getIngredientName(Object ingredient) {
        if (ingredient instanceof ItemStack stack) {
            if (stack.isEmpty()) {
                return "empty";
            }

            return BuiltInRegistries.ITEM
                    .getKey(stack.getItem())
                    .getPath();
        }

        return ingredient.toString();
    }

    @Override
    public IPacketRegistry getPacketRegistry() {
        return new PacketRegistryDatabase();
    }
}
