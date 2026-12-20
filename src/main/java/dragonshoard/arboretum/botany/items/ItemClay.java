package dragonshoard.arboretum.botany.items;

import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.api.core.IModelManager;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.core.util.Translator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class ItemClay extends ItemBotany implements IColoredItem {

    public ItemClay() {
        super("clay");
    }

    @Override
    public void registerModel(Item item, IModelManager manager) {
        for (EnumFlowerColor color : EnumFlowerColor.values()) {
        	manager.registerItemModel(
        	        item,
        	        color.ordinal(),
        	        Constants.ASSETS,
        	        "clay" // ItemClay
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
                Translator.translateToLocalUnformatted("item.botany.clay.name")
                        .replace("%s", color.getFlowerColorAllele().getColorName())
        );
    }
}