package dragonshoard.api.inventory;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;

public interface IItemHandlerFiltered extends IItemHandler {

    default ItemStack getFilter(int slot) {
        return getStackInSlot(slot);
    }
}