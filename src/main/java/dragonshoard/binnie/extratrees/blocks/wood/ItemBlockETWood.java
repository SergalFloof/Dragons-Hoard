
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.wood.WoodManager;

import dragonshoard.forestry.api.arboriculture.IWoodType;
import dragonshoard.forestry.arboriculture.IWoodTyped;
import dragonshoard.forestry.arboriculture.items.ItemBlockWood;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.item.ItemStack;

public class ItemBlockETWood<V extends Block & IWoodTyped>
        extends ItemBlockWood<V> {

    public ItemBlockETWood(V block) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        IWoodTyped wood = getBlock();
        int metadata = stack.getDamageValue();
        IWoodType woodType = wood.getWoodType(metadata);

        return Component.literal(
                WoodManager.getDisplayName(wood, woodType)
        );
    }
}
