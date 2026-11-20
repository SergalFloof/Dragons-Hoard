package dragonshoard.forestry.botany.items;


import dragonshoard.binnie.core.util.I18N;
import dragonshoard.forestry.botany.blocks.PlantType;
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
            I18N.localise("botany.plant." + plantType.getSerializedName())
        );
    }
}