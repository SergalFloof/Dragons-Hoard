package dragonshoard.arboretum.botany.items;


import dragonshoard.arboretum.botany.blocks.PlantType;
import dragonshoard.core.util.Translator;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class ItemWeed extends BlockItem {

    public ItemWeed(Block block) {
        super(block, new Item.Properties());
    }

    @Override
    public Component getName(ItemStack stack) {
        int metadata = stack.getDamageValue();
        PlantType plantType = PlantType.values()[metadata];

        return Component.literal(
            Translator.translateToLocal("botany.plant." + plantType.getSerializedName())
        );
    }
}