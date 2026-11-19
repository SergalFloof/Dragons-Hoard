package dragonshoard.binnie.core.util;

import net.minecraft.world.item.ItemStack;

public class ItemStackUtil {

    public static boolean isItemEqual(
            ItemStack a,
            ItemStack b,
            boolean matchDamage,
            boolean matchNBT
    ) {
        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }

        if (a.getItem() != b.getItem()) {
            return false;
        }

        if (matchDamage && a.getItem().canBeDepleted()) {
            if (a.getDamageValue() != b.getDamageValue()) {
                return false;
            }
        }

        return !matchNBT || ItemStack.isSameItemSameTags(a, b);
    }
}