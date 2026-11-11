package dragonshoard.forestry.apiculture.items;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Config;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.items.ItemForestry;

public class ItemHoneyComb extends ItemForestry
        implements IColoredItem, IItemModelRegister {

    public ItemHoneyComb() {
        super();
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        // The model uses item-property overrides registered by ProxyRenderClient.
        manager.registerItemModel(item, 0, "bee_combs");
    }

    @Override
    public String getDescriptionId(ItemStack stack) {
        EnumHoneyComb honeyComb =
                EnumHoneyComb.get(stack.getDamageValue());

        return super.getDescriptionId(stack) + "." + honeyComb.name;
    }

    private static EnumHoneyComb getRandomCombType(
            Random random,
            boolean includeSecret
    ) {
        List<EnumHoneyComb> validCombs =
                new ArrayList<>(EnumHoneyComb.VALUES.length);

        for (EnumHoneyComb honeyComb : EnumHoneyComb.VALUES) {
            if (!honeyComb.isSecret() || includeSecret) {
                validCombs.add(honeyComb);
            }
        }

        if (validCombs.isEmpty()) {
            return null;
        }

        return validCombs.get(random.nextInt(validCombs.size()));
    }

    public ItemStack getRandomComb(
            int amount,
            Random random,
            boolean includeSecret
    ) {
        EnumHoneyComb honeyComb =
                getRandomCombType(random, includeSecret);

        if (honeyComb == null) {
            return ItemStack.EMPTY;
        }

        return get(honeyComb, amount);
    }

    public ItemStack get(EnumHoneyComb honeyComb, int amount) {
        ItemStack stack = new ItemStack(this, amount);
        stack.setDamageValue(honeyComb.ordinal());
        return stack;
    }

    @Override
    public int getColorFromItemstack(
            ItemStack itemstack,
            int tintIndex
    ) {
        EnumHoneyComb honeyComb =
                EnumHoneyComb.get(itemstack.getDamageValue());

        if (tintIndex == 1) {
            return honeyComb.primaryColor;
        }

        return honeyComb.secondaryColor;
    }
}