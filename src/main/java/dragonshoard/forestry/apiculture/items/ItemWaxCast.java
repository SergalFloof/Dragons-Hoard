package dragonshoard.forestry.apiculture.items;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.core.items.ICraftingPlan;
import dragonshoard.forestry.core.items.ItemForestry;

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