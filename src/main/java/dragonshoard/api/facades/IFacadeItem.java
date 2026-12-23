
package dragonshoard.api.facades;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public interface IFacadeItem {

    @Nullable
    default FacadeType getFacadeType(@Nonnull ItemStack stack) {
        IFacade facade = getFacade(stack);

        if (facade == null) {
            return null;
        }

        return facade.getType();
    }

    @Nonnull
    ItemStack getFacadeForBlock(BlockState state);

    ItemStack createFacadeStack(IFacade facade);

    @Nullable
    IFacade getFacade(@Nonnull ItemStack stack);
}
