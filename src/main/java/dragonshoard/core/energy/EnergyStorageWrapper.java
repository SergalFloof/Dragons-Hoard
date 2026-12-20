package dragonshoard.core.energy;

import dragonshoard.arboretum.energy.EnergyManager;
import net.minecraftforge.energy.IEnergyStorage;

/**
 * Wraps an {@link EnergyManager} to provide restrictions on extraction of receiving of energy.
 */
public class EnergyStorageWrapper implements IEnergyStorage {
	private final IEnergyStorage energyStorage;
	private final EnergyTransferMode mode;

	public EnergyStorageWrapper(
	        IEnergyStorage energyStorage,
	        EnergyTransferMode mode) {
	    this.energyStorage = energyStorage;
	    this.mode = mode;
	}

	@Override
	public boolean canExtract() {
	    return mode.canExtract() && energyStorage.canExtract();
	}

	@Override
	public boolean canReceive() {
		return mode.canReceive() && energyStorage.canReceive();
	}

	@Override
	public int receiveEnergy(int maxReceive, boolean simulate) {
		if (mode.canReceive()) {
			return energyStorage.receiveEnergy(maxReceive, simulate);
		} else {
			return 0;
		}
	}

	@Override
	public int extractEnergy(int maxExtract, boolean simulate) {
		if (mode.canExtract()) {
			return energyStorage.extractEnergy(maxExtract, simulate);
		} else {
			return 0;
		}
	}

	@Override
	public int getEnergyStored() {
		return energyStorage.getEnergyStored();
	}

	@Override
	public int getMaxEnergyStored() {
		return energyStorage.getMaxEnergyStored();
	}
}
