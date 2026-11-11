
package dragonshoard.forestry.food;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import dragonshoard.forestry.api.modules.ForestryModule;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.food.items.ItemRegistryFood;
import dragonshoard.forestry.modules.BlankForestryModule;
import dragonshoard.forestry.modules.ForestryModuleUids;

@ForestryModule(
        containerID = Constants.MOD_ID,
        moduleID = ForestryModuleUids.FOOD,
        name = "Food",
        author = "SirSengir",
        url = Constants.URL,
        unlocalizedDescription = "for.module.food.description"
)
public class ModuleFood extends BlankForestryModule {

    @Nullable
    private static ItemRegistryFood items;

    public static ItemRegistryFood getItems() {
        return Preconditions.checkNotNull(items);
    }

    @Override
    public void registerItemsAndBlocks() {
        // Food items are registered through ItemRegistration.
        // Resolve them after Forge has processed the item registry event.
    }

    public static void initializeRegistries() {
        items = new ItemRegistryFood();
    }
}
