
package dragonshoard.binnie.extratrees.blocks.wood;

import dragonshoard.binnie.extratrees.wood.WoodManager;
import dragonshoard.forestry.api.arboriculture.IWoodType;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public class ItemETSlab extends ItemBlockETWood<BlockETSlab> {

    public ItemETSlab(
            BlockETSlab block,
            BlockETSlab slab,
            BlockETSlab doubleSlab) {
        super(block);
    }

    @Override
    public Component getName(ItemStack stack) {
        BlockETSlab wood = getBlock();
        int meta = stack.getDamageValue();
        IWoodType woodType = wood.getWoodType(meta);

        return Component.literal(
                WoodManager.getDisplayName(wood, woodType)
        );
    }
}
