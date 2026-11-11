
package forestry.food;

import com.google.common.base.Preconditions;

import javax.annotation.Nullable;

import forestry.api.modules.ForestryModule;
import forestry.core.config.Constants;
import forestry.food.items.ItemRegistryFood;
import forestry.modules.BlankForestryModule;
import forestry.modules.ForestryModuleUids;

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
