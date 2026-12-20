package dragonshoard.arboretum.apiculture.items;

import dragonshoard.arboretum.core.items.ICraftingPlan;
import dragonshoard.arboretum.core.items.ItemForestry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemWaxCast extends ItemForestry implements ICraftingPlan {

    public ItemWaxCast() {
        super(new Item.Properties()
                .stacksTo(1)
                .durability(16));
    }

    @Override
    public ItemStack planUsed(ItemStack plan, ItemStack result) {
        plan.setDamageValue(plan.getDamageValue() + result.getCount());

        if (plan.getDamageValue() >= plan.getMaxDamage()) {
            return ItemStack.EMPTY;
        }

        return plan;
    }

    @Override
    public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
        return false;
    }
}