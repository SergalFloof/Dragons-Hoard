package dragonshoard.arboretum.botany.items;


import dragonshoard.arboretum.botany.blocks.BlockCeramicBrick;
import dragonshoard.arboretum.botany.ceramic.brick.CeramicBrickPair;
import dragonshoard.arboretum.core.items.IColoredItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

public class ItemCeramicBrick extends BlockItem implements IColoredItem {

    public ItemCeramicBrick(BlockCeramicBrick block) {
        super(block, new Properties());
    }

    @Override
    public int getColorFromItemstack(ItemStack stack, int tintIndex) {
        CeramicBrickPair ceramic = new CeramicBrickPair(stack);

        if (tintIndex == 1) {
            return ceramic.getColorFirst()
                .getFlowerColorAllele()
                .getColor(false);
        } else if (tintIndex == 2) {
            return ceramic.getColorSecond()
                .getFlowerColorAllele()
                .getColor(false);
        }

        return 0xFFFFFF;
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.literal(new CeramicBrickPair(stack).getName());
    }
}