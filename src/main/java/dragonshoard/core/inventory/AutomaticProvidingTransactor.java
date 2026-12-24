package dragonshoard.core.inventory;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.inventory.IItemTransactor;

import javax.annotation.Nonnull;

import net.minecraft.world.item.ItemStack;

public enum AutomaticProvidingTransactor implements IItemTransactor.IItemExtractable {

    INSTANCE;

    @Nonnull
    @Override
    public ItemStack extract(
            IStackFilter filter,
            int min,
            int max,
            boolean simulate
    ) {
        return ItemStack.EMPTY;
    }
}