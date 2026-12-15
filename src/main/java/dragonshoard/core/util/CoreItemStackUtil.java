package dragonshoard.core.util;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

public final class CoreItemStackUtil {

    public static final int WILDCARD_VALUE = 32767;

    private CoreItemStackUtil() {
    }

    public static boolean isIdenticalItem(ItemStack lhs, ItemStack rhs) {
        if (lhs == rhs) {
            return true;
        }

        if (lhs.isEmpty() || rhs.isEmpty()) {
            return false;
        }

        if (lhs.getItem() != rhs.getItem()) {
            return false;
        }

        if (lhs.getDamageValue() != WILDCARD_VALUE
                && lhs.getDamageValue() != rhs.getDamageValue()) {
            return false;
        }

        return ItemStack.isSameItemSameTags(lhs, rhs);
    }

    public static boolean isIdenticalItemIgnoreCaps(
            ItemStack lhs, ItemStack rhs) {

        if (lhs == rhs) {
            return true;
        }

        if (lhs.isEmpty() || rhs.isEmpty()
                || lhs.getItem() != rhs.getItem()) {
            return false;
        }

        if (lhs.getDamageValue() != WILDCARD_VALUE
                && lhs.getDamageValue() != rhs.getDamageValue()) {
            return false;
        }

        CompoundTag leftTag = lhs.getTag();
        CompoundTag rightTag = rhs.getTag();

        return leftTag == null
                ? rightTag == null
                : leftTag.equals(rightTag);
    }

    public static boolean areItemStacksEqualIgnoreCount(
            ItemStack a, ItemStack b) {

        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() && b.isEmpty();
        }

        return ItemStack.isSameItemSameTags(a, b);
    }

    public static boolean isItemEqual(
            ItemStack a,
            ItemStack b,
            boolean matchDamage,
            boolean matchNBT) {

        if (a.isEmpty() || b.isEmpty()) {
            return false;
        }

        if (a.getItem() != b.getItem()) {
            return false;
        }

        if (matchDamage
                && a.getItem().canBeDepleted()
                && a.getDamageValue() != b.getDamageValue()) {
            return false;
        }

        return !matchNBT || ItemStack.isSameItemSameTags(a, b);
    }
}