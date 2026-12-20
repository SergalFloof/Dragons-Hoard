
package dragonshoard.arboretum.core.gui;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.core.machines.storage.WindowCompartment;

public enum CoreGUI implements IGUID {
    COMPARTMENT;

    public Window getWindow(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        return switch (this) {
            case COMPARTMENT ->
                    new WindowCompartment(player, inventory, side);
        };
    }

    @Override
    @Nullable
    public Window getWindow(
            final Player player,
            final Level world,
            final int x,
            final int y,
            final int z,
            final Dist side
    ) {
        final BlockEntity blockEntity =
                world.getBlockEntity(new BlockPos(x, y, z));

        Container inventory = null;

        if (blockEntity instanceof Container container) {
            inventory = container;
        }

        return this.getWindow(player, inventory, side);
    }
}
