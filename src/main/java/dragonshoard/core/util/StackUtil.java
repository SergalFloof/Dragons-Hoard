
package dragonshoard.core.util;

import dragonshoard.api.items.IList;
import dragonshoard.api.recipes.IngredientStack;
import dragonshoard.api.recipes.StackDefinition;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collector;
import java.util.stream.Collectors;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class StackUtil {

    @Nonnull
    public static final ItemStack EMPTY = ItemStack.EMPTY;

    private static final Map<Item, List<StackMatchingPredicate>> matchingPredicates =
            new HashMap<>();

    public static boolean canMerge(@Nonnull ItemStack a, @Nonnull ItemStack b) {
        return !a.isEmpty()
                && !b.isEmpty()
                && ItemStack.isSameItemSameTags(a, b);
    }

    @Nonnull
    public static ItemStack getItemStackForState(BlockState state) {
        Item item = state.getBlock().asItem();
        return item == net.minecraft.world.item.Items.AIR
                ? EMPTY
                : new ItemStack(item);
    }

    public static boolean contains(@Nonnull ItemStack required, @Nonnull ItemStack container) {
        return canMerge(required, container)
                && container.getCount() >= required.getCount();
    }

    public static boolean contains(
            @Nonnull ItemStack required,
            Collection<ItemStack> containers
    ) {
        for (ItemStack possible : containers) {
            if (possible == null) {
                throw new NullPointerException("Found a null itemstack in " + containers);
            }
            if (contains(required, possible)) {
                return true;
            }
        }
        return false;
    }

    public static boolean contains(
            @Nonnull StackDefinition stackDefinition,
            @Nonnull ItemStack stack
    ) {
        return !stack.isEmpty()
                && stackDefinition.filter.matches(stack)
                && stack.getCount() >= stackDefinition.count;
    }

    public static boolean contains(
            @Nonnull StackDefinition stackDefinition,
            @Nonnull NonNullList<ItemStack> stacks
    ) {
        return stacks.stream().anyMatch(stack -> contains(stackDefinition, stack));
    }

    public static boolean contains(
            @Nonnull IngredientStack ingredientStack,
            @Nonnull ItemStack stack
    ) {
        return !stack.isEmpty()
                && ingredientStack.ingredient.test(stack)
                && stack.getCount() >= ingredientStack.count;
    }

    public static boolean contains(
            @Nonnull IngredientStack ingredientStack,
            @Nonnull NonNullList<ItemStack> stacks
    ) {
        return stacks.stream().anyMatch(stack -> contains(ingredientStack, stack));
    }

    public static boolean containsAll(
            Collection<ItemStack> required,
            Collection<ItemStack> containers
    ) {
        for (ItemStack req : required) {
            if (req == null) {
                throw new NullPointerException("Found a null itemstack in " + containers);
            }
            if (!req.isEmpty() && !contains(req, containers)) {
                return false;
            }
        }
        return true;
    }

    public static CompoundTag stripNonFunctionNbt(@Nonnull ItemStack from) {
        CompoundTag tag = from.getTag();

        if (tag == null) {
            return new CompoundTag();
        }

        CompoundTag copy = tag.copy();
        copy.remove("_data");
        return copy;
    }

    public static boolean doesStackNbtMatch(
            @Nonnull ItemStack target,
            @Nonnull ItemStack with
    ) {
        return stripNonFunctionNbt(target).equals(stripNonFunctionNbt(with));
    }

    /**
     * Legacy OreDictionary matching is no longer available.
     * Use item tags or recipe ingredients for modern matching.
     */
    @Deprecated
    public static boolean doesEitherStackMatch(
            @Nonnull ItemStack stackA,
            @Nonnull ItemStack stackB
    ) {
        return canMerge(stackA, stackB);
    }

    public static boolean canStacksOrListsMerge(
            @Nonnull ItemStack stack1,
            @Nonnull ItemStack stack2
    ) {
        if (stack1.isEmpty() || stack2.isEmpty()) {
            return false;
        }

        if (stack1.getItem() instanceof IList list) {
            return list.matches(stack1, stack2);
        }

        if (stack2.getItem() instanceof IList list) {
            return list.matches(stack2, stack1);
        }

        return ItemStack.isSameItemSameTags(stack1, stack2);
    }

    public static boolean matchesStackOrList(
            @Nonnull ItemStack filterOrList,
            @Nonnull ItemStack test
    ) {
        if (filterOrList.isEmpty() || test.isEmpty()) {
            return false;
        }

        if (filterOrList.getItem() instanceof IList list) {
            return list.matches(filterOrList, test);
        }

        return canMerge(filterOrList, test);
    }

    public static int mergeStacks(
            @Nonnull ItemStack mergeSource,
            @Nonnull ItemStack mergeTarget,
            boolean doMerge
    ) {
        if (!canMerge(mergeSource, mergeTarget)) {
            return 0;
        }

        int mergeCount = Math.min(
                mergeTarget.getMaxStackSize() - mergeTarget.getCount(),
                mergeSource.getCount()
        );

        if (mergeCount < 1) {
            return 0;
        }

        if (doMerge) {
            mergeTarget.grow(mergeCount);
        }

        return mergeCount;
    }

    public static boolean isCraftingEquivalent(
            @Nonnull ItemStack base,
            @Nonnull ItemStack comparison,
            boolean oreDictionary
    ) {
        if (isMatchingItem(base, comparison, true, false)) {
            return true;
        }

        // OreDictionary matching must be replaced with explicit item tags.
        return false;
    }

    /**
     * Legacy OreDictionary ID matching is no longer supported.
     */
    @Deprecated
    public static boolean isCraftingEquivalent(
            int[] oreIDs,
            ItemStack comparison
    ) {
        return false;
    }

    public static boolean isMatchingItemOrList(
            ItemStack base,
            ItemStack comparison
    ) {
        if (base.isEmpty() || comparison.isEmpty()) {
            return false;
        }

        if (base.getItem() instanceof IList list) {
            return list.matches(base, comparison);
        }

        if (comparison.getItem() instanceof IList list) {
            return list.matches(comparison, base);
        }

        return isMatchingItem(base, comparison, true, false);
    }

    public static boolean isMatchingItem(
            @Nonnull ItemStack base,
            @Nonnull ItemStack comparison
    ) {
        return isMatchingItem(base, comparison, true, true);
    }

    public static boolean isEqualItem(
            @Nonnull ItemStack base,
            @Nonnull ItemStack comparison
    ) {
        if (!isMatchingItem(base, comparison, false, true)) {
            return false;
        }

        return isWildcard(base) || isWildcard(comparison)
                || base.getDamageValue() == comparison.getDamageValue();
    }

    public static boolean isMatchingItem(
            @Nonnull ItemStack base,
            @Nonnull ItemStack comparison,
            boolean matchDamage,
            boolean matchNBT
    ) {
        if (base.isEmpty() || comparison.isEmpty()) {
            return false;
        }

        if (base.getItem() != comparison.getItem()) {
            return false;
        }

        if (matchDamage
                && base.isDamageableItem()
                && !isWildcard(base)
                && !isWildcard(comparison)
                && base.getDamageValue() != comparison.getDamageValue()) {
            return false;
        }

        if (matchNBT) {
            CompoundTag baseTag = base.getTag();
            CompoundTag comparisonTag = comparison.getTag();

            if (baseTag != null && !baseTag.equals(comparisonTag)) {
                return false;
            }
        } else {
            List<StackMatchingPredicate> predicates =
                    matchingPredicates.getOrDefault(
                            base.getItem(),
                            Collections.emptyList()
                    );

            for (StackMatchingPredicate predicate : predicates) {
                if (!predicate.isMatching(base, comparison)) {
                    return false;
                }
            }
        }

        return true;
    }

    public static void registerMatchingPredicate(
            @Nonnull Item forItem,
            @Nonnull StackMatchingPredicate predicate
    ) {
        List<StackMatchingPredicate> predicates =
                matchingPredicates.computeIfAbsent(forItem, item -> new ArrayList<>());
        predicates.add(predicate);
    }

    public static boolean isWildcard(@Nonnull ItemStack stack) {
        return isWildcard(stack.getDamageValue());
    }

    public static boolean isWildcard(int damage) {
        return damage == -1 || damage == 32767;
    }

    public static NonNullList<ItemStack> listOf() {
        return NonNullList.create();
    }

    public static NonNullList<ItemStack> listOf(ItemStack... stacks) {
        NonNullList<ItemStack> list = NonNullList.withSize(stacks.length, EMPTY);

        for (int i = 0; i < stacks.length; i++) {
            list.set(i, stacks[i]);
        }

        return list;
    }

    @Nonnull
    public static <T> T asNonNull(@Nullable T obj) {
        if (obj == null) {
            throw new NullPointerException("Object was null!");
        }
        return obj;
    }

    @Nonnull
    public static <T> T asNonNullSoft(@Nullable T obj, @Nonnull T fallback) {
        return obj == null ? fallback : obj;
    }

    @Nonnull
    public static ItemStack asNonNullSoft(@Nullable ItemStack stack) {
        return asNonNullSoft(stack, EMPTY);
    }

    public static <E> Collector<E, ?, NonNullList<E>> nonNullListCollector() {
        return Collectors.toCollection(NonNullList::create);
    }

    public static int hash(@Nonnull ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        return Objects.hash(
                stack.getItem(),
                stack.getDamageValue(),
                stack.getTag()
        );
    }

    public static NonNullList<ItemStack> mergeSameItems(List<ItemStack> items) {
        NonNullList<ItemStack> stacks = NonNullList.create();

        for (ItemStack toAdd : items) {
            boolean found = false;

            for (ItemStack stack : stacks) {
                if (canMerge(stack, toAdd)) {
                    stack.grow(toAdd.getCount());
                    found = true;
                    break;
                }
            }

            if (!found) {
                stacks.add(toAdd.copy());
            }
        }

        return stacks;
    }
}
