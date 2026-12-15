
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.apache.commons.lang3.tuple.Pair;

import dragonshoard.core.util.Stack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class ItemStackUtil {
    public static final int WILDCARD_VALUE = 32767;

    /**
     * Compares item identity, legacy damage/metadata, and components.
     * The legacy wildcard value matches any damage value for the same item.
     */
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

    public static boolean isIdenticalItemIgnoreCaps(ItemStack lhs, ItemStack rhs) {
        if (lhs == rhs) {
            return true;
        }
        if (lhs.isEmpty() || rhs.isEmpty() || lhs.getItem() != rhs.getItem()) {
            return false;
        }
        if (lhs.getDamageValue() != WILDCARD_VALUE
                && lhs.getDamageValue() != rhs.getDamageValue()) {
            return false;
        }

        CompoundTag leftTag = lhs.getTag();
        CompoundTag rightTag = rhs.getTag();
        return leftTag == null ? rightTag == null : leftTag.equals(rightTag);
    }

    @Nullable
    public static String getItemNameFromRegistryAsString(Item item) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        return id == null ? null : id.toString();
    }

    @Nullable
    public static String getStringForItemStack(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return null;
        }

        String itemName = getItemNameFromRegistryAsString(itemStack.getItem());
        if (itemName == null) {
            return null;
        }

        int damage = itemStack.getDamageValue();
        return damage != WILDCARD_VALUE ? itemName + ':' + damage : itemName;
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

    public static Pair<NonNullList<ItemStack>, NonNullList<String>> condenseStacks(
            NonNullList<ItemStack> stacks, NonNullList<String> dicts) {
        NonNullList<ItemStack> condensed = NonNullList.create();
        NonNullList<String> condensedDicts = NonNullList.create();

        nextItem:
        for (int i = 0; i < stacks.size(); i++) {
            ItemStack stack = stacks.get(i);
            if (stack.isEmpty()) {
                continue;
            }

            for (ItemStack cached : condensed) {
                if (ItemStack.isSameItemSameTags(cached, stack)) {
                    cached.grow(stack.getCount());
                    continue nextItem;
                }
            }

            String dict = i < dicts.size() ? dicts.get(i) : "";

            if (!dict.isEmpty()) {
                for (int j = 0; j < condensedDicts.size(); j++) {
                    if (dict.equals(condensedDicts.get(j))) {
                        condensed.get(j).grow(stack.getCount());
                        continue nextItem;
                    }
                }
            }

            condensed.add(stack.copy());
            condensedDicts.add(dict);
        }

        return Pair.of(condensed, condensedDicts);
    }

    public static boolean containsItemStack(Iterable<ItemStack> list, ItemStack itemStack) {
        for (ItemStack listStack : list) {
            if (isIdenticalItem(listStack, itemStack)) {
                return true;
            }
        }
        return false;
    }

    public static int containsSets(
            NonNullList<ItemStack> set, NonNullList<ItemStack> stock) {
        return containsSets(set, stock, false, false);
    }

    public static int containsSets(
            NonNullList<ItemStack> set,
            NonNullList<ItemStack> stock,
            boolean oreDictionary,
            boolean craftingTools) {
        int totalSets = 0;
        NonNullList<ItemStack> required = condenseStacks(set);
        NonNullList<ItemStack> offered = condenseStacks(stock);

        for (ItemStack req : required) {
            int reqCount = 0;

            for (ItemStack offer : offered) {
                if (isCraftingEquivalent(req, offer, oreDictionary, craftingTools)) {
                    int stackCount = offer.getCount() / req.getCount();
                    reqCount = Math.max(reqCount, stackCount);
                }
            }

            if (reqCount == 0) {
                return 0;
            }
            totalSets = totalSets == 0 ? reqCount : Math.min(totalSets, reqCount);
        }

        return totalSets;
    }

    public static int containsSets(
            NonNullList<ItemStack> set,
            NonNullList<ItemStack> stock,
            NonNullList<String> oreDicts,
            boolean craftingTools) {
        int totalSets = 0;

        Pair<NonNullList<ItemStack>, NonNullList<String>> condensed =
                condenseStacks(set, oreDicts);

        NonNullList<ItemStack> required = condensed.getLeft();
        NonNullList<String> requiredTags = condensed.getRight();
        NonNullList<ItemStack> offered = condenseStacks(stock);

        for (int i = 0; i < required.size(); i++) {
            ItemStack req = required.get(i);
            String requiredTag = requiredTags.get(i);
            int foundCount = 0;

            for (ItemStack offer : offered) {
                if (isCraftingEquivalent(req, offer, requiredTag, craftingTools)) {
                    foundCount += offer.getCount();
                }
            }

            foundCount /= req.getCount();

            if (foundCount == 0) {
                return 0;
            }
            totalSets = totalSets == 0
                    ? foundCount
                    : Math.min(totalSets, foundCount);
        }

        return totalSets;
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
            if (!isIdenticalItem(set1.get(i), set2.get(i))) {
                return false;
            }
        }
        return true;
    }

    public static boolean isCraftingEquivalent(ItemStack base, ItemStack comparison) {
        if (base.isEmpty() || comparison.isEmpty()
                || base.getItem() != comparison.getItem()) {
            return false;
        }

        if (base.getDamageValue() != WILDCARD_VALUE
                && base.getDamageValue() != comparison.getDamageValue()) {
            return false;
        }

        CompoundTag baseTag = base.getTag();
        return baseTag == null || baseTag.isEmpty()
                || ItemStack.isSameItemSameTags(base, comparison);
    }

    public static boolean isCraftingEquivalent(
            ItemStack base,
            ItemStack comparison,
            boolean oreDictionary,
            boolean craftingTools) {
        if (isCraftingEquivalent(base, comparison, craftingTools)) {
            return true;
        }

        return oreDictionary && shareAnyTag(base, comparison);
    }

    public static boolean isCraftingEquivalent(
            ItemStack base,
            ItemStack comparison,
            @Nullable String oreDict,
            boolean craftingTools) {
        if (isCraftingEquivalent(base, comparison, craftingTools)) {
            return true;
        }

        return oreDict != null && !oreDict.isEmpty()
                && stackHasTag(comparison, LegacyOreTagUtil.getLegacyOreTag(oreDict));
    }

    public static boolean isCraftingEquivalent(
            ItemStack base, ItemStack comparison, boolean craftingTools) {
        if (base.isEmpty() || comparison.isEmpty()) {
            return false;
        }

        return craftingTools && isCraftingToolEquivalent(base, comparison)
                || isCraftingEquivalent(base, comparison);
    }

    public static boolean isCraftingToolEquivalent(
            ItemStack base, ItemStack comparison) {
        if (base.isEmpty() || comparison.isEmpty()
                || base.getItem() != comparison.getItem()) {
            return false;
        }

        CompoundTag baseTag = base.getTag();

        if (baseTag == null || baseTag.isEmpty()) {
            return true;
        }

        return base.getDamageValue() == WILDCARD_VALUE
                || base.getDamageValue() == comparison.getDamageValue();
    }

    private static boolean shareAnyTag(ItemStack first, ItemStack second) {
        if (first.isEmpty() || second.isEmpty()) {
            return false;
        }

        return first.getTags().anyMatch(tag -> second.is(tag));
    }

    private static boolean stackHasTag(ItemStack stack, ResourceLocation tagId) {
        if (stack.isEmpty() || tagId == null) {
            return false;
        }

        TagKey<Item> tag = TagKey.create(
                net.minecraft.core.registries.Registries.ITEM, tagId);
        return stack.is(tag);
    }

    

    public static void dropItemStackAsEntity(
            ItemStack items, Level level, double x, double y, double z) {
        dropItemStackAsEntity(items, level, x, y, z, 10);
    }

    public static void dropItemStackAsEntity(
            ItemStack items, Level level, BlockPos pos) {
        dropItemStackAsEntity(items, level, pos.getX(), pos.getY(), pos.getZ(), 10);
    }

    public static void dropItemStackAsEntity(
            ItemStack items,
            Level level,
            double x,
            double y,
            double z,
            int delayForPickup) {
        if (items.isEmpty() || level.isClientSide) {
            return;
        }

        float spread = 0.7F;
        double dx = level.random.nextFloat() * spread + (1.0F - spread) * 0.5D;
        double dy = level.random.nextFloat() * spread + (1.0F - spread) * 0.5D;
        double dz = level.random.nextFloat() * spread + (1.0F - spread) * 0.5D;

        ItemEntity entity = new ItemEntity(level, x + dx, y + dy, z + dz, items.copy());
        entity.setPickUpDelay(delayForPickup);
        level.addFreshEntity(entity);
    }

    public static ItemStack copyWithRandomSize(
            ItemStack template, int max, Random rand) {
        int size = max <= 0 ? 1 : rand.nextInt(max);
        return createCopyWithCount(template, Math.min(size, template.getMaxStackSize()));
    }

    @Nullable
    public static Block getBlock(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }

        Item item = stack.getItem();
        return item instanceof BlockItem blockItem ? blockItem.getBlock() : null;
    }

    public static boolean equals(Block block, ItemStack stack) {
        return block == getBlock(stack);
    }

    public static boolean equals(BlockState state, ItemStack stack) {
        return state.getBlock() == getBlock(stack);
    }

    /**
     * Retained for source compatibility. Modern Minecraft does not expose the
     * old block metadata model, so nonzero legacy metadata cannot be compared
     * reliably through this overload.
     */
    public static boolean equals(Block block, int meta, ItemStack stack) {
        return block == getBlock(stack)
                && (meta == 0 || meta == stack.getDamageValue());
    }

    public static List<ItemStack> parseItemStackStrings(
            String[] itemStackStrings, int missingMetaValue) {
        return getItemStacks(Stack.parseStackStrings(itemStackStrings, missingMetaValue));
    }

    public static List<ItemStack> parseItemStackStrings(
            String itemStackStrings, int missingMetaValue) {
        return getItemStacks(Stack.parseStackStrings(itemStackStrings, missingMetaValue));
    }

    @Nullable
    public static ItemStack parseItemStackString(
            String itemStackString, int missingMetaValue) {
        Stack stack = Stack.parseStackString(itemStackString, missingMetaValue);
        return stack == null ? null : getItemStack(stack);
    }

    private static List<ItemStack> getItemStacks(List<Stack> stacks) {
        List<ItemStack> itemStacks = new ArrayList<>(stacks.size());

        for (Stack stack : stacks) {
            Item item = stack.getItem();
            if (item != null) {
                itemStacks.add(new ItemStack(item, 1));
            }
        }

        return itemStacks;
    }

    @Nullable
    private static ItemStack getItemStack(Stack stack) {
        Item item = stack.getItem();
        return item == null ? null : new ItemStack(item, 1);
    }

    /**
     * Compares item stacks while ignoring count.
     */
    public static boolean areItemStacksEqualIgnoreCount(ItemStack a, ItemStack b) {
        if (a.isEmpty() || b.isEmpty()) {
            return a.isEmpty() && b.isEmpty();
        }

        return ItemStack.isSameItemSameTags(a, b);
    }
    

/**
 * Compares two stacks using the requested damage and NBT matching rules.
 *
 * Damage is only compared for items that can be depleted.
 * Count is ignored.
 */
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

    if (matchDamage
            && a.getItem().canBeDepleted()
            && a.getDamageValue() != b.getDamageValue()) {
        return false;
    }

    return !matchNBT || ItemStack.isSameItemSameTags(a, b);
}

}
