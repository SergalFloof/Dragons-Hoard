
package dragonshoard.binnie.extrabees.init;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.items.ItemBeeDictionary;
import dragonshoard.binnie.extrabees.items.ItemBeeHive;
import dragonshoard.binnie.extrabees.items.ItemHoneyComb;
import dragonshoard.binnie.extrabees.items.ItemHoneyCrystal;
import dragonshoard.binnie.extrabees.items.ItemHoneyDrop;
import dragonshoard.binnie.extrabees.items.ItemMiscProduct;
import dragonshoard.binnie.extrabees.items.ItemPropolis;
import dragonshoard.binnie.extrabees.items.types.ExtraBeeItems;
import dragonshoard.binnie.extrabees.modules.ModuleCore;
import dragonshoard.forestry.api.core.Tabs;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;

public final class ItemRegister {

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(
                    ForgeRegistries.ITEMS,
                    ExtraBees.MODID
            );

    private ItemRegister() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }

    private static <T extends Item> T registerItem(
            String name,
            T item
    ) {
        ITEMS.register(name, () -> item);
        return item;
    }

    public static void preInitItems() {
        ModuleCore.honeyCrystal = registerItem(
                "honey_crystal",
                new ItemHoneyCrystal()
        );

        ModuleCore.honeyDrop = registerItem(
                "honey_drop",
                new ItemHoneyDrop()
        );

        ModuleCore.comb = registerItem(
                "honey_comb",
                new ItemHoneyComb()
        );

        ModuleCore.propolis = registerItem(
                "propolis",
                new ItemPropolis()
        );

        ModuleCore.itemMisc = registerItem(
                "misc_products",
                new ItemMiscProduct(
                        Tabs.tabApiculture,
                        ExtraBeeItems.values()
                )
        );

        ModuleCore.dictionaryBees = registerItem(
                "dictionary",
                new ItemBeeDictionary()
        );

        registerItem(
                "hive",
                new ItemBeeHive(ModuleCore.hive)
        );

        registerItem(
                "ectoplasm",
                new BlockItem(
                        ModuleCore.ectoplasm,
                        new Item.Properties()
                )
        );
    }
}
