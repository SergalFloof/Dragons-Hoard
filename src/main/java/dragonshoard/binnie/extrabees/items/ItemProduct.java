
package dragonshoard.binnie.extrabees.items;

import dragonshoard.binnie.extrabees.items.types.IEBEnumItem;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.NonNullList;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

public class ItemProduct<E extends IEBEnumItem> extends Item implements IItemModelRegister {

    protected final E[] types;

    public ItemProduct(E[] types) {
        super(new Item.Properties().stacksTo(64));
        this.types = types;
    }

    /**
     * Gets the subtype represented by an ItemStack.
     */
    public E get(ItemStack stack) {
        int damage = stack.getDamageValue();

        if (damage >= 0 && damage < this.types.length) {
            return this.types[damage];
        }

        return this.types[0];
    }

    /**
     * Creates an ItemStack for the specified subtype.
     */
    public ItemStack getStack(E type, int amount) {
        ItemStack stack = new ItemStack(this, amount);
        stack.setDamageValue(type.ordinal());
        return stack;
    }

    @Override
    public Component getName(ItemStack stack) {
        E type = get(stack);
        return Component.literal(type.getName(stack));
    }

    @Override
    public void fillItemCategory(
            CreativeModeTab tab,
            NonNullList<ItemStack> items
    ) {
        if (this.isInCreativeTab(tab)) {
            for (E type : this.types) {
                if (type.isActive()) {
                    items.add(getStack(type, 1));
                }
            }
        }
    }

    @OnlyIn(Dist.CLIENT)
    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (E type : this.types) {
            manager.registerItemModel(item, type.ordinal());
        }
    }
}
