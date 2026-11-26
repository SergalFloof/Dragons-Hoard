package dragonshoard.forestry.botany.items;



import dragonshoard.forestry.api.botany.genetics.EnumFlowerColor;
import dragonshoard.forestry.botany.blocks.BlockCeramic;
import dragonshoard.forestry.core.items.IColoredItem;
import dragonshoard.forestry.core.utils.Translator;
import dragonshoard.forestry.registration.ItemRegistration;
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
        		Translator.translateToLocalFormatted(
                "botany.ceramic.name",
                Translator.translateToLocal("botany.color." + color.getSerializedName())
            )
        );
    }
    
    @Override
    public ItemStack get(int size) {
        ItemStack stack = new ItemStack(ItemRegistration.BOTANY_CERAMIC_MISC.get(), size);
        stack.setDamageValue(ordinal());
        return stack;
    }
}