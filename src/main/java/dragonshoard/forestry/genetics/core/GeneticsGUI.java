
package dragonshoard.forestry.genetics.core;

import dragonshoard.forestry.apiculture.genetics.gui.database.WindowApiaristDatabase;
import dragonshoard.forestry.core.gui.IGUID;
import dragonshoard.forestry.core.gui.minecraft.Window;
import dragonshoard.forestry.genetics.gui.analyst.WindowAnalyst;
import dragonshoard.forestry.genetics.gui.punnett.WindowPunnettSquare;
import dragonshoard.forestry.genetics.machine.acclimatiser.WindowAcclimatiser;
import dragonshoard.forestry.genetics.machine.analyser.WindowAnalyser;
import dragonshoard.forestry.genetics.machine.craftgui.WindowGeneBank;
import dragonshoard.forestry.genetics.machine.craftgui.WindowGeneBankMaster;
import dragonshoard.forestry.genetics.machine.genepool.WindowGenepool;
import dragonshoard.forestry.genetics.machine.incubator.WindowIncubator;
import dragonshoard.forestry.genetics.machine.inoculator.WindowInoculator;
import dragonshoard.forestry.genetics.machine.isolator.WindowIsolator;
import dragonshoard.forestry.genetics.machine.polymeriser.WindowPolymeriser;
import dragonshoard.forestry.genetics.machine.sequencer.WindowSequencer;
import dragonshoard.forestry.genetics.machine.splicer.WindowSplicer;
import dragonshoard.forestry.lepidopterology.genetics.gui.database.WindowLepidopteristDatabase;
import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.api.distmarker.Dist;

import javax.annotation.Nullable;

public enum GeneticsGUI implements IGUID {

    GENEPOOL(WindowGenepool::new),
    ISOLATOR(WindowIsolator::new),
    SEQUENCER(WindowSequencer::new),
    POLYMERISER(WindowPolymeriser::new),
    INOCULATOR(WindowInoculator::new),
    GENE_BANK(WindowGeneBank::new),
    ANALYSER(WindowAnalyser::new),
    INCUBATOR(WindowIncubator::new),
    DATABASE(WindowGeneBank::new),
    DATABASE_MASTER(WindowGeneBankMaster::new),
    APIARIST_DATABASE((player, inventory, side) ->
            WindowApiaristDatabase.create(player, side, false)),
    APIARIST_DATABASE_MASTER((player, inventory, side) ->
            WindowApiaristDatabase.create(player, side, true)),
    LEPIDOPTERIST_DATABASE((player, inventory, side) ->
    WindowLepidopteristDatabase.create(player, side, false)),
LEPIDOPTERIST_DATABASE_MASTER((player, inventory, side) ->
    WindowLepidopteristDatabase.create(player, side, true)),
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
