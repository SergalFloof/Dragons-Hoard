package dragonshoard.core.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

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
        return damage != CoreItemStackUtil.WILDCARD_VALUE ? itemName + ':' + damage : itemName;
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
}