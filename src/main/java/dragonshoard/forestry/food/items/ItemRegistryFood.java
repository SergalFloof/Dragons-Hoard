
package forestry.food.items;

import forestry.core.items.ItemForestryFood;
import forestry.core.items.ItemRegistry;
import forestry.registration.ItemRegistration;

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
