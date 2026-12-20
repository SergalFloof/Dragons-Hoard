
package dragonshoard.arboretum.food.items;

import dragonshoard.arboretum.core.items.ItemForestryFood;
import dragonshoard.arboretum.core.items.ItemRegistry;
import dragonshoard.arboretum.registration.ItemRegistration;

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
