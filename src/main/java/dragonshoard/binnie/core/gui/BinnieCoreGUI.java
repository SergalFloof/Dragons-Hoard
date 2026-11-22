
package dragonshoard.binnie.core.gui;

import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.fieldkit.WindowFieldKit;
import dragonshoard.forestry.core.gui.genesis.WindowGenesis;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.core.machines.storage.WindowCompartment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public enum BinnieCoreGUI implements IBinnieGUID {
    COMPARTMENT,
    FIELD_KIT,
    GENESIS;

    public Window getWindow(
            final Player player,
            @Nullable final Container inventory,
            final Dist side
    ) {
        return switch (this) {
            case COMPARTMENT ->
                    new WindowCompartment(player, inventory, side);

            case FIELD_KIT ->
                    new WindowFieldKit(player, null, side);

            case GENESIS ->
                    new WindowGenesis(player, null, side);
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
