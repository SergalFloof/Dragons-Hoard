
package dragonshoard.binnie.extrabees.gui;

import javax.annotation.Nullable;

import dragonshoard.binnie.extrabees.genetics.gui.database.WindowApiaristDatabase;
import dragonshoard.binnie.extrabees.machines.frame.window.WindowAlvearyFrame;
import dragonshoard.binnie.extrabees.machines.hatchery.window.WindowAlvearyHatchery;
import dragonshoard.binnie.extrabees.machines.mutator.window.WindowAlvearyMutator;
import dragonshoard.binnie.extrabees.machines.stimulator.window.WindowAlvearyStimulator;
import dragonshoard.forestry.core.gui.IBinnieGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.Container;
import net.minecraft.core.BlockPos;

import net.minecraftforge.api.distmarker.Dist;

public enum ExtraBeesGUID implements IBinnieGUID {
    ALVEARY_MUTATOR,
    ALVEARY_FRAME,
    ALVEARY_STIMULATOR,
    ALVEARY_HATCHERY,
    DATABASE,
    DATABASE_MASTER;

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
        Window window = null;

        final BlockPos pos = new BlockPos(x, y, z);
        final BlockEntity blockEntity = world.getBlockEntity(pos);

        Container inventory = null;

        if (blockEntity instanceof Container container) {
            inventory = container;
        }

        switch (this) {
            case ALVEARY_MUTATOR:
                window = WindowAlvearyMutator.create(player, inventory, side);
                break;

            case ALVEARY_FRAME:
                window = WindowAlvearyFrame.create(player, inventory, side);
                break;

            case ALVEARY_STIMULATOR:
                window = WindowAlvearyStimulator.create(player, inventory, side);
                break;

            case ALVEARY_HATCHERY:
                window = WindowAlvearyHatchery.create(player, inventory, side);
                break;

            case DATABASE:
                window = WindowApiaristDatabase.create(player, side, false);
                break;

            case DATABASE_MASTER:
                window = WindowApiaristDatabase.create(player, side, true);
                break;

            default:
                break;
        }

        return window;
    }
}
