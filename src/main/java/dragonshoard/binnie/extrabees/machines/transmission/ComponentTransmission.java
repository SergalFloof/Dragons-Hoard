package dragonshoard.binnie.extrabees.machines.transmission;

import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.machines.Machine;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraftforge.energy.CapabilityEnergy;
import net.minecraftforge.energy.IEnergyStorage;

import java.util.LinkedList;
import java.util.List;

public class ComponentTransmission extends ComponentBeeModifier implements IBeeModifier, IBeeListener {
	public ComponentTransmission(final Machine machine) {
		super(machine);
	}

	@Override
	public void onUpdate() {
		super.onUpdate();

		int energy = this.getUtil().getPoweredMachine().getEnergyStored();
		if (energy == 0) {
			return;
		}
		final TileExtraBeeAlveary tile = (TileExtraBeeAlveary) this.getMachine().getTileEntity();
		final List<IEnergyStorage> handlers = new LinkedList<>();
		for (IMultiblockComponent component : tile.getAlvearyBlocks()) {
			if (!(component instanceof TileEntity)) {
				continue;
			}
			TileEntity alvearyTile = (TileEntity) component;
			if (alvearyTile != tile && alvearyTile.hasCapability(CapabilityEnergy.ENERGY, EnumFacing.NORTH)) {
				handlers.add(alvearyTile.getCapability(CapabilityEnergy.ENERGY, EnumFacing.NORTH));
			}
		}
		if (handlers.isEmpty()) {
			return;
		}
		final int maxOutput = 500;
		int output = energy / handlers.size();
		if (output > maxOutput) {
			output = maxOutput;
		}
		if (output < 1) {
			output = 1;
		}
		for (final IEnergyStorage handler : handlers) {
			final int recieved = handler.receiveEnergy(output, false);
			this.getUtil().getPoweredMachine().receiveEnergy(-recieved, false);
			energy = this.getUtil().getPoweredMachine().getEnergyStored();
			if (energy <= 0) {
				return;
			}
		}
	}
}
