package dragonshoard.computers.shared.common;

import net.minecraft.world.item.ItemStack;

public interface IColouredItem
{
    int getColour( ItemStack stack );

    ItemStack setColour( ItemStack stack, int colour );
}
