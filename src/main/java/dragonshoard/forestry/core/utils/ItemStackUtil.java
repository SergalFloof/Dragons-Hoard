
package dragonshoard.forestry.core.utils;

import javax.annotation.Nullable;
import org.apache.commons.lang3.tuple.Pair;

import dragonshoard.core.util.CoreItemStackUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public abstract class ItemStackUtil {


   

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
        NonNullList<ItemStack> required = CoreItemStackUtil.condenseStacks(set);
        NonNullList<ItemStack> offered = CoreItemStackUtil.condenseStacks(stock);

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
        NonNullList<ItemStack> offered = CoreItemStackUtil.condenseStacks(stock);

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

    

    public static boolean isCraftingEquivalent(ItemStack base, ItemStack comparison) {
        if (base.isEmpty() || comparison.isEmpty()
                || base.getItem() != comparison.getItem()) {
            return false;
        }

        if (base.getDamageValue() != CoreItemStackUtil.WILDCARD_VALUE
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

        return base.getDamageValue() == CoreItemStackUtil.WILDCARD_VALUE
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

    
}
