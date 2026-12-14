
package dragonshoard.forestry.apiculture.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.IEnergyStorage;

import dragonshoard.forestry.api.climate.IClimateControlled;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.apiculture.blocks.BlockAlvearyType;
import dragonshoard.forestry.core.network.packets.PacketActiveUpdate;
import dragonshoard.forestry.core.tiles.IActivatable;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.energy.EnergyHelper;
import dragonshoard.forestry.energy.EnergyManager;
import dragonshoard.forestry.energy.EnergyTransferMode;

public abstract class TileAlvearyClimatiser extends TileAlveary
        implements IActivatable, IAlvearyComponent.Climatiser {

    private static final int WORK_CYCLES = 1;
    private static final int ENERGY_PER_OPERATION = 50;

    protected interface IClimitiserDefinition {
        float getChangePerTransfer();

        float getBoundaryUp();

        float getBoundaryDown();
    }

    private final EnergyManager energyManager;
    private final IClimitiserDefinition definition;

    private final LazyOptional<IEnergyStorage> energyCapability;

    private int workingTime;

    // Client-side activity state.
    private boolean active;

    protected TileAlvearyClimatiser(
            BlockEntityType<?> tileEntityType,
            BlockPos pos,
            BlockState state,
            BlockAlvearyType type,
            IClimitiserDefinition definition) {

        super(tileEntityType, pos, state, type);

        this.definition = definition;
        this.energyManager = new EnergyManager(1000, 2000);
        this.energyManager.setExternalMode(EnergyTransferMode.RECEIVE);
        this.energyManager.setChangeHandler(energy -> setChanged());

        this.energyCapability = LazyOptional.of(
                () -> energyManager.getCapability(ForgeCapabilities.ENERGY)
        );
    }

    /* Updating */

    @Override
    public void changeClimate(int tick, IClimateControlled climateControlled) {
        if (workingTime < 20
                && EnergyHelper.consumeEnergyToDoWork(
                        energyManager,
                        WORK_CYCLES,
                        ENERGY_PER_OPERATION)) {

            // One tick of work for every 10 RF.
            workingTime += ENERGY_PER_OPERATION / 10;
        }

        if (workingTime > 0) {
            workingTime--;

            climateControlled.addTemperatureChange(
                    definition.getChangePerTransfer(),
                    definition.getBoundaryDown(),
                    definition.getBoundaryUp());
        }

        setActive(workingTime > 0);
    }

    /* Loading and saving */

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energyManager.readFromNBT(tag);
        workingTime = tag.getInt("Heating");

        setActive(workingTime > 0);
    }

    @Override
    public void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        energyManager.writeToNBT(tag);
        tag.putInt("Heating", workingTime);
    }

    /* Network */

    @Override
    protected void encodeDescriptionPacket(CompoundTag packetData) {
        super.encodeDescriptionPacket(packetData);
        packetData.putBoolean("Active", active);
    }

    @Override
    protected void decodeDescriptionPacket(CompoundTag packetData) {
        super.decodeDescriptionPacket(packetData);
        setActive(packetData.getBoolean("Active"));
    }

    /* IActivatable */

    @Override
    public boolean isActive() {
        return active;
    }

    @Override
    public void setActive(boolean active) {
        if (this.active == active) {
            return;
        }

        this.active = active;

        if (level != null) {
            if (level.isClientSide) {
                level.sendBlockUpdated(
                        worldPosition,
                        getBlockState(),
                        getBlockState(),
                        net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
            } else {
                NetworkUtil.sendNetworkPacket(
                        new PacketActiveUpdate(this),
                        worldPosition,
                        level);
            }
        }
    }

    /* Energy capability */

    @Override
    @Nullable
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing) {

        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }

        return super.getCapability(capability, facing);
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    public EnergyManager getEnergyManager() {
        return energyManager;
    }
}
