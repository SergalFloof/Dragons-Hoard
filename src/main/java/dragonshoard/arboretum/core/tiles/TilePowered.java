
package dragonshoard.arboretum.core.tiles;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.api.core.IErrorLogic;
import dragonshoard.arboretum.core.circuits.ISpeedUpgradable;
import dragonshoard.arboretum.core.errors.EnumErrorCode;
import dragonshoard.arboretum.core.network.IStreamableGui;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.render.TankRenderInfo;
import dragonshoard.arboretum.energy.EnergyHelper;
import dragonshoard.arboretum.energy.EnergyManager;
import dragonshoard.core.energy.EnergyTransferMode;


public abstract class TilePowered extends TileBase
implements IRenderableTile, ISpeedUpgradable, IStreamableGui {

	private static final int WORK_TICK_INTERVAL = 5;
	private static final String NBT_WORK_COUNTER = "WorkCounter";
	private static final String NBT_TICKS_PER_WORK_CYCLE = "TicksPerWorkCycle";

	private final EnergyManager energyManager;

	private int workCounter;
	private int ticksPerWorkCycle;
	private int energyPerWorkCycle;

	protected float speedMultiplier = 1.0f;
	protected float powerMultiplier = 1.0f;

	private int noPowerTime;

	protected TilePowered(
	        BlockEntityType<?> type,
	        BlockPos pos,
	        BlockState state,
	        int maxTransfer,
	        int capacity
	) {
	    super(type, pos, state);
	    this.energyManager = new EnergyManager(maxTransfer, capacity);
	    this.energyManager.setExternalMode(EnergyTransferMode.RECEIVE);
	    this.energyManager.setChangeHandler(energy -> setChanged());
	    this.ticksPerWorkCycle = 4;
	}

	public EnergyManager getEnergyManager() {
		return energyManager;
	}

	public int getWorkCounter() {
		return workCounter;
	}

	public void setTicksPerWorkCycle(int ticksPerWorkCycle) {
		this.ticksPerWorkCycle = ticksPerWorkCycle;
		this.workCounter = 0;
	}

	public int getTicksPerWorkCycle() {
		if (level != null && level.isClientSide) {
			return ticksPerWorkCycle;
		}

		return Math.round(ticksPerWorkCycle / speedMultiplier);
	}

	public void setEnergyPerWorkCycle(int energyPerWorkCycle) {
		this.energyPerWorkCycle =
				EnergyHelper.scaleForDifficulty(energyPerWorkCycle);
	}

	public int getEnergyPerWorkCycle() {
		return Math.round(energyPerWorkCycle * powerMultiplier);
	}

	/* State information */

	public boolean hasResourcesMin(float percentage) {
		return false;
	}

	public boolean hasFuelMin(float percentage) {
		return false;
	}

	public abstract boolean hasWork();

	@Override
	protected void updateServerSide() {
		super.updateServerSide();

		if (!updateOnInterval(WORK_TICK_INTERVAL)) {
			return;
		}

		IErrorLogic errorLogic = getErrorLogic();

		boolean disabled = isRedstoneActivated();
		errorLogic.setCondition(disabled, EnumErrorCode.DISABLED_BY_REDSTONE);

		if (disabled) {
			return;
		}

		if (!hasWork()) {
			return;
		}

		int ticksPerWorkCycle = getTicksPerWorkCycle();

		if (workCounter < ticksPerWorkCycle) {
			int energyPerWorkCycle = getEnergyPerWorkCycle();

			boolean consumedEnergy = EnergyHelper.consumeEnergyToDoWork(
					energyManager,
					ticksPerWorkCycle,
					energyPerWorkCycle
					);

			if (consumedEnergy) {
				errorLogic.setCondition(false, EnumErrorCode.NO_POWER);
				workCounter++;
				noPowerTime = 0;
			} else {
				noPowerTime++;

				if (noPowerTime > 4) {
					errorLogic.setCondition(true, EnumErrorCode.NO_POWER);
				}
			}
		}

		if (workCounter >= ticksPerWorkCycle && workCycle()) {
			workCounter = 0;
		}
	}

	protected abstract boolean workCycle();

	public int getProgressScaled(int scale) {
		int ticksPerWorkCycle = getTicksPerWorkCycle();

		if (ticksPerWorkCycle == 0) {
			return 0;
		}

		return workCounter * scale / ticksPerWorkCycle;
	}

	/* Saving and loading */

	@Override
	protected void saveAdditional(CompoundTag tag) {
		super.saveAdditional(tag);
		energyManager.writeToNBT(tag);
		tag.putInt(NBT_WORK_COUNTER, workCounter);
		tag.putInt(NBT_TICKS_PER_WORK_CYCLE, ticksPerWorkCycle);
	}

	@Override
	public void load(CompoundTag tag) {
		super.load(tag);
		energyManager.readFromNBT(tag);

		if (tag.contains(NBT_WORK_COUNTER)) {
			workCounter = tag.getInt(NBT_WORK_COUNTER);
		}

		if (tag.contains(NBT_TICKS_PER_WORK_CYCLE)) {
			ticksPerWorkCycle = tag.getInt(NBT_TICKS_PER_WORK_CYCLE);
		}
	}

	/* GUI data */

	@Override
	public void writeGuiData(PacketBufferForestry data) {
		energyManager.writeData(data);
		data.writeVarInt(workCounter);
		data.writeVarInt(getTicksPerWorkCycle());
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void readGuiData(PacketBufferForestry data) {
		energyManager.readData(data);
		workCounter = data.readVarInt();
		ticksPerWorkCycle = data.readVarInt();
	}

	/* ISpeedUpgradable */

	@Override
	public void applySpeedUpgrade(double speedChange, double powerChange) {
		speedMultiplier += speedChange;
		powerMultiplier += powerChange;
		workCounter = 0;
	}

	/* IRenderableTile */

	@Override
	public TankRenderInfo getResourceTankInfo() {
		return TankRenderInfo.EMPTY;
	}

	@Override
	public TankRenderInfo getProductTankInfo() {
		return TankRenderInfo.EMPTY;
	}

	/* Capabilities */


	@Override
	public <T> LazyOptional<T> getCapability(
			Capability<T> capability,
			@Nullable Direction direction
			) {
		T energyCapability = energyManager.getCapability(capability);

		if (energyCapability != null) {
			return LazyOptional.of(() -> energyCapability);
		}

		return super.getCapability(capability, direction);
	}

}
