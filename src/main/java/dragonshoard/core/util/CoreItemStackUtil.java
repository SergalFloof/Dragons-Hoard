package dragonshoard.core.util;

import java.util.Random;

import net.minecraft.core.NonNullList;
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
    
    /**
     * Merges as much of the giver stack as possible into the receptor.
     */
    public static void mergeStacks(ItemStack giver, ItemStack receptor) {
        if (giver.isEmpty() || receptor.isEmpty()
                || receptor.getCount() >= receptor.getMaxStackSize()
                || !ItemStack.isSameItemSameTags(receptor, giver)) {
            return;
        }

        int amount = Math.min(
                giver.getCount(),
                receptor.getMaxStackSize() - receptor.getCount());

        receptor.grow(amount);
        giver.shrink(amount);
    }

    public static ItemStack createCopyWithCount(ItemStack stack, int count) {
        return stack.copyWithCount(count);
    }

    public static NonNullList<ItemStack> condenseStacks(NonNullList<ItemStack> stacks) {
        NonNullList<ItemStack> condensed = NonNullList.create();

        nextItem:
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }

            for (ItemStack cached : condensed) {
                if (ItemStack.isSameItemSameTags(cached, stack)) {
                    cached.grow(stack.getCount());
                    continue nextItem;
                }
            }

            condensed.add(stack.copy());
        }

        return condensed;
    }
    
    public static boolean containsItemStack(Iterable<ItemStack> list, ItemStack itemStack) {
        for (ItemStack listStack : list) {
            if (CoreItemStackUtil.isIdenticalItem(listStack, itemStack)) {
                return true;
            }
        }
        return false;
    }
    
    public static boolean equalSets(
            NonNullList<ItemStack> set1, NonNullList<ItemStack> set2) {
        if (set1 == set2) {
            return true;
        }
        if (set1.size() != set2.size()) {
            return false;
        }

        for (int i = 0; i < set1.size(); i++) {
            if (!CoreItemStackUtil.isIdenticalItem(set1.get(i), set2.get(i))) {
                return false;
            }
        }
        return true;
    }
    
    public static ItemStack copyWithRandomSize(
            ItemStack template, int max, Random rand) {
        int size = max <= 0 ? 1 : rand.nextInt(max);
        return createCopyWithCount(template, Math.min(size, template.getMaxStackSize()));
    }
}