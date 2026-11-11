
package dragonshoard.forestry.food.items;

import dragonshoard.forestry.core.items.ItemForestryFood;
import dragonshoard.forestry.core.items.ItemRegistry;
import dragonshoard.forestry.registration.ItemRegistration;

public class ItemRegistryFood extends ItemRegistry {

    public final ItemForestryFood honeyedSlice;
    public final ItemForestryFood ambrosia;
    public final ItemForestryFood honeyPot;

    public ItemRegistryFood() {
        honeyedSlice = ItemRegistration.HONEYED_SLICE.get();
        ambrosia = ItemRegistration.AMBROSIA.get();
        honeyPot = ItemRegistration.HONEY_POT.get();
    }
}
