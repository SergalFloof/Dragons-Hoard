package dragonshoard.arboretum.core.utils.datastructures;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import dragonshoard.arboretum.core.utils.ItemStackUtil;
import dragonshoard.core.util.datastructures.StackMap;

public class ItemStackMap<T> extends StackMap<ItemStack, T> {

    private static final long serialVersionUID = -8511966739130702305L;

    @Override
    protected boolean areEqual(ItemStack a, Object b) {
        if (b instanceof ItemStack) {
            ItemStack other = (ItemStack) b;
            return ItemStackUtil.isCraftingEquivalent(other, a);
        }

        if (b instanceof Item) {
            return !a.isEmpty() && a.getItem() == b;
        }

        if (b instanceof String) {
            ResourceLocation id = ResourceLocation.tryParse((String) b);

            if (id == null || a.isEmpty()) {
                return false;
            }

            TagKey<Item> tag = TagKey.create(Registries.ITEM, id);

            return BuiltInRegistries.ITEM.getTag(tag)
                    .map(items -> items.stream()
                            .anyMatch(holder -> holder.value() == a.getItem()))
                    .orElse(false);
        }

        return false;
    }

    @Override
    protected boolean isValidKey(Object key) {
        return key instanceof ItemStack
                || key instanceof Item
                || key instanceof String;
    }

    @Override
    protected ItemStack getStack(Object key) {
        if (key instanceof ItemStack) {
            return (ItemStack) key;
        }

        return ItemStack.EMPTY;
    }
}
