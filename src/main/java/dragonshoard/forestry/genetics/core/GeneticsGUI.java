package dragonshoard.forestry.genetics.core;

import dragonshoard.forestry.core.gui.IBinnieGUID;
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
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;

import javax.annotation.Nullable;

public enum GeneticsGUI implements IBinnieGUID {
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

	public Window getWindow(EntityPlayer player, @Nullable IInventory object, Side side) {
		return windowFactory.create(player, object, side);
	}

	@Override
	public Window getWindow(EntityPlayer player, World world, int x, int y, int z, Side side) {
		TileEntity tileEntity = world.getTileEntity(new BlockPos(x, y, z));
		IInventory object = null;
		if (tileEntity instanceof IInventory) {
			object = (IInventory) tileEntity;
		}
		return getWindow(player, object, side);
	}

	public interface WindowFactory {
		Window create(EntityPlayer player, @Nullable IInventory inventory, Side side);
	}
}
