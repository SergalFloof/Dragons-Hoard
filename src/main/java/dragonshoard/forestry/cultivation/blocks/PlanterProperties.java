
package dragonshoard.forestry.cultivation.blocks;

import com.google.common.base.Preconditions;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.blocks.MachineProperties;
import dragonshoard.forestry.cultivation.tiles.TilePlanter;

public class PlanterProperties<T extends TilePlanter> extends MachineProperties<T> {

    PlanterProperties(Class<T> teClass, String name) {
        super(teClass, name);
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        ResourceLocation itemNameFromRegistry =
                BuiltInRegistries.ITEM.getKey(item);

        Preconditions.checkNotNull(
                itemNameFromRegistry,
                "No registry name for item");

        String identifier = itemNameFromRegistry.getPath();

        manager.registerItemModel(item, 0, identifier);
        manager.registerItemModel(item, 1, identifier);
    }
}
