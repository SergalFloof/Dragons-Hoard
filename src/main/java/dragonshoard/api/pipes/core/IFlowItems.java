package dragonshoard.api.pipes.core;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import dragonshoard.api.core.IStackFilter;
import dragonshoard.api.pipes.IInjectable;

import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;

public interface IFlowItems extends IInjectable {

    @Deprecated
    default int tryExtractItems(
            int count,
            Direction from,
            @Nullable DyeColor colour,
            IStackFilter filter
    ) {
        return tryExtractItems(count, from, colour, filter, false);
    }

    int tryExtractItems(
            int count,
            Direction from,
            @Nullable DyeColor colour,
            IStackFilter filter,
            boolean simulate
    );

    void insertItemsForce(
            @Nonnull ItemStack itemStack,
            Direction from,
            @Nullable DyeColor colour,
            double speed
    );

    void sendPhantomItem(
            @Nonnull ItemStack itemStack,
            @Nullable Direction from,
            @Nullable Direction to,
            @Nullable DyeColor colour
    );
}