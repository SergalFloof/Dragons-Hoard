package dragonshoard.forestry.botany.items;


import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.api.core.IModelManager;
import dragonshoard.forestry.core.items.IColoredItem;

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
            manager.registerItemModel(item, color.ordinal());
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
            I18N.localise(
                "item.botany.clay.name",
                color.getFlowerColorAllele().getColorName()
            )
        );
    }
}