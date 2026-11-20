package dragonshoard.binnie.botany.items;

import dragonshoard.binnie.botany.api.genetics.EnumFlowerColor;
import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.binnie.botany.blocks.BlockCeramic;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemCeramic extends BlockItem implements IColoredItem {

    public ItemCeramic(BlockCeramic block) {
        super(block, new Properties());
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
                "botany.ceramic.name",
                I18N.localise("botany.color." + color.getSerializedName())
            )
        );
    }
}