package dragonshoard.forestry.botany.items;


import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.core.IItemModelRegister;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.Translator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class ItemPigment extends Item implements IItemModelRegister, IColoredItem {

    public ItemPigment() {
        super(new Item.Properties());
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
        	manager.registerItemModel(
        	        item,
        	        color.ordinal(),
        	        Constants.BOTANY_MOD_ID,
        	        "pigment"
        	);
        }
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        EnumFlowerColor color = EnumFlowerColor.get(stack.getDamageValue());
        return color.getFlowerColorAllele().getColor(false);
    }

    @Override
    public Component getName(ItemStack stack) {
        EnumFlowerColor color = EnumFlowerColor.get(stack.getDamageValue());

        return Component.literal(
        		Translator.translateToLocalFormatted(
                "item.botany.pigment.name",
                color.getFlowerColorAllele().getColorName()
            )
        );
    }

    /**
     * Adds all flower-color variants to the Botany creative tab.
     * Call this from the creative-tab contents event.
     */
    public void addCreativeItems(List<ItemStack> items) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
            ItemStack stack = new ItemStack(this);
            stack.setDamageValue(color.ordinal());
            items.add(stack);
        }
    }
}