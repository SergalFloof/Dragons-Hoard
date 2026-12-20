package dragonshoard.arboretum.botany.items;



import dragonshoard.arboretum.api.botany.genetics.EnumFlowerColor;
import dragonshoard.arboretum.botany.blocks.BlockCeramic;
import dragonshoard.arboretum.core.items.IColoredItem;
import dragonshoard.core.util.Translator;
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

        String colorName = Translator.translateToLocal(
                "botany.color." + color.getSerializedName()
        );

        return Component.literal(
                Translator.translateToLocalUnformatted("botany.ceramic.name")
                        .replace("%s", colorName)
        );
    }
}