
package dragonshoard.arboretum.farming.tiles;

import java.io.IOException;

import dragonshoard.arboretum.api.multiblock.IFarmComponent;
import dragonshoard.arboretum.api.multiblock.IFarmController;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.energy.EnergyHelper;
import dragonshoard.arboretum.energy.EnergyManager;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

public class TileFarmGearbox extends TileFarm implements IFarmComponent.Active {

    private static final int WORK_CYCLES = 4;
    private static final int ENERGY_PER_OPERATION = WORK_CYCLES * 50;

    private final EnergyManager energyManager = new EnergyManager(200, 10000);

    private int activationDelay;
    private int previousDelays;
    private int workCounter;

    private LazyOptional<IEnergyStorage> energyCapability = LazyOptional.empty();

    public TileFarmGearbox(
            BlockEntityType<?> type,
            BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state) {
        super(type, pos, state);
        energyManager.setChangeHandler(energy -> setChanged());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        energyManager.readFromNBT(tag);
        activationDelay = tag.getInt("ActivationDelay");
        previousDelays = tag.getInt("PrevDelays");
        workCounter = tag.getInt("WorkCounter");
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        energyManager.writeToNBT(tag);
        tag.putInt("ActivationDelay", activationDelay);
        tag.putInt("PrevDelays", previousDelays);
        tag.putInt("WorkCounter", workCounter);
    }

    @Override
    public void updateServer(int tickCount) {
        if (energyManager.getEnergyStored() <= 0) {
            return;
        }

        if (activationDelay > 0) {
            activationDelay--;
            return;
        }

        // Hard limit of four work cycles per second.
        if (workCounter < WORK_CYCLES
                && EnergyHelper.consumeEnergyToDoWork(
                        energyManager, WORK_CYCLES, ENERGY_PER_OPERATION)) {
            workCounter++;
        }

        if (workCounter >= WORK_CYCLES && tickCount % 5 == 0) {
            IFarmController farmController = getMultiblockLogic().getController();

            if (farmController != null && farmController.doWork()) {
                workCounter = 0;
                previousDelays = 0;
            } else {
                // Increase the delay when the farm has no work to perform.
                activationDelay = Math.min(10 * previousDelays, 120);
                previousDelays++;
            }
        }
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side ticking required.
    }

    public EnergyManager getEnergyManager() {
        return energyManager;
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side) {
        if (capability == ForgeCapabilities.ENERGY) {
            if (!energyCapability.isPresent()) {
                energyCapability = LazyOptional.of(() -> energyManager);
            }
            return energyCapability.cast();
        }

        return super.getCapability(capability, side);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
        energyCapability = LazyOptional.empty();
    }

	@Override
	public void writeGuiData(PacketBufferForestry data) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void readGuiData(PacketBufferForestry data) throws IOException {
		// TODO Auto-generated method stub
		
	}
}
