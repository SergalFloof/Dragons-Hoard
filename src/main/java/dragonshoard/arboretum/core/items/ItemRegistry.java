package dragonshoard.arboretum.core.items;

import java.util.Locale;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.registries.ForgeRegistries;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.proxy.Proxies;
import dragonshoard.arboretum.core.utils.MigrationHelper;
import dragonshoard.arboretum.modules.InternalModuleHandler;
import dragonshoard.arboretum.modules.ModuleManager;
import dragonshoard.core.util.Log;

public abstract class ItemRegistry {

    protected static <T extends Item> T registerItem(T item, String name) {
        if (ModuleManager.getInternalHandler().getStage()
                != InternalModuleHandler.Stage.REGISTER) {
            throw new RuntimeException("Tried to register Item outside of REGISTER");
        }

        if (!name.equals(name.toLowerCase(Locale.ENGLISH))) {
            Log.error("Name must be lowercase");
        }

        ResourceLocation id = new ResourceLocation(Constants.MOD_ID, name);

        MigrationHelper.addItemName(name);

        /*
         * Items should be registered through Forestry's modern registration
         * event or DeferredRegister. This method assumes the project's
         * existing registration flow can register the item here.
         */
        ForgeRegistries.ITEMS.register(id, item);

        Proxies.common.registerItem(item);
        return item;
    }

    protected static void registerOreDict(String oreDictName, ItemStack itemStack) {
        // OreDictionary was removed. Use item tags for modern recipe matching.
        // Register the corresponding tag in data/<namespace>/tags/items/.
    }

    public static ItemStack createItemForOreName(String oreName, String registryName) {
        ItemStack oreItem = new ItemStack(
                registerItem(new ItemForestry(), registryName));

        // OreDictionary registration was replaced by item tags.
        // Add the item to the equivalent tag through data resources.
        return oreItem;
    }
}
