
package dragonshoard.arboretum.genetics.core;

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

import dragonshoard.arboretum.core.gui.IGUID;
import dragonshoard.arboretum.core.gui.minecraft.Window;
import dragonshoard.arboretum.genetics.gui.analyst.WindowAnalyst;
import dragonshoard.arboretum.genetics.gui.punnett.WindowPunnettSquare;
import dragonshoard.arboretum.genetics.machine.acclimatiser.WindowAcclimatiser;
import dragonshoard.arboretum.genetics.machine.analyser.WindowAnalyser;
import dragonshoard.arboretum.genetics.machine.craftgui.WindowGeneBank;
import dragonshoard.arboretum.genetics.machine.genepool.WindowGenepool;
import dragonshoard.arboretum.genetics.machine.incubator.WindowIncubator;
import dragonshoard.arboretum.genetics.machine.inoculator.WindowInoculator;
import dragonshoard.arboretum.genetics.machine.isolator.WindowIsolator;
import dragonshoard.arboretum.genetics.machine.polymeriser.WindowPolymeriser;
import dragonshoard.arboretum.genetics.machine.sequencer.WindowSequencer;
import dragonshoard.arboretum.genetics.machine.splicer.WindowSplicer;

public enum GeneticsGUI implements IGUID {

    GENEPOOL(WindowGenepool::new),
    ISOLATOR(WindowIsolator::new),
    SEQUENCER(WindowSequencer::new),
    POLYMERISER(WindowPolymeriser::new),
    INOCULATOR(WindowInoculator::new),
    GENE_BANK(WindowGeneBank::new),
    ANALYSER(WindowAnalyser::new),
    INCUBATOR(WindowIncubator::new),
    ACCLIMATISER(WindowAcclimatiser::new),
    SPLICER(WindowSplicer::new),
    ANALYST(WindowAnalyst.create(false, false)),
    REGISTRY(WindowAnalyst.create(true, false)),
    MASTER_REGISTRY(WindowAnalyst.create(true, true)),
    PUNNETT_SQUARE(WindowPunnettSquare::create);

    private final WindowFactory windowFactory;

    GeneticsGUI(WindowFactory windowFactory) {
        this.windowFactory = windowFactory;
    }

    @Nullable
    public Window getWindow(
            Player player,
            @Nullable Container inventory,
            Dist side
    ) {
        return windowFactory.create(player, inventory, side);
    }

    @Override
    @Nullable
    public Window getWindow(
            Player player,
            Level world,
            int x,
            int y,
            int z,
            Dist side
    ) {
        BlockPos pos = new BlockPos(x, y, z);
        var blockEntity = world.getBlockEntity(pos);

        Container inventory = blockEntity instanceof Container container
                ? container
                : null;

        return getWindow(player, inventory, side);
    }

    public interface WindowFactory {
        Window create(
                Player player,
                @Nullable Container inventory,
                Dist side
        );
    }
}
