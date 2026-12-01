
package dragonshoard.forestry.apiculture.multiblock;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.energy.EnergyStorage;
import net.minecraftforge.energy.IEnergyStorage;

import dragonshoard.forestry.api.apiculture.DefaultBeeListener;
import dragonshoard.forestry.api.apiculture.DefaultBeeModifier;
import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IAlvearyComponent;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.apiculture.blocks.BlockAlvearyType;

public class TileAlvearyTransmission extends TileAlveary
        implements IAlvearyComponent.Active,
        IAlvearyComponent.BeeModifier,
        IAlvearyComponent.BeeListener {

    private static final int ENERGY_CAPACITY = 10_000;
    private static final int MAX_OUTPUT = 500;

    private final EnergyStorage energyStorage =
            new EnergyStorage(ENERGY_CAPACITY);

    private LazyOptional<IEnergyStorage> energyCapability =
            LazyOptional.of(() -> energyStorage);

    private static final IBeeModifier BEE_MODIFIER =
            new DefaultBeeModifier();

    private static final IBeeListener BEE_LISTENER =
            new DefaultBeeListener();

    public TileAlvearyTransmission(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {

        super(type, pos, state, BlockAlvearyType.TRANSMISSION);
    }

    @Override
    public IBeeModifier getBeeModifier() {
        return BEE_MODIFIER;
    }

    @Override
    public IBeeListener getBeeListener() {
        return BEE_LISTENER;
    }

    @Override
    public void updateServer(int tickCount) {
        Level level = getLevel();

        if (level == null || level.isClientSide) {
            return;
        }

        int energy = energyStorage.getEnergyStored();

        if (energy <= 0) {
            return;
        }

        var controller = getMultiblockLogic().getController();

        if (controller == null || !controller.isAssembled()) {
            return;
        }

        java.util.List<IEnergyStorage> receivers =
                new java.util.ArrayList<>();

        for (IMultiblockComponent component : controller.getComponents()) {
            if (!(component instanceof BlockEntity blockEntity)) {
                continue;
            }

            if (blockEntity == this) {
                continue;
            }

            IEnergyStorage handler = blockEntity.getCapability(
                    ForgeCapabilities.ENERGY,
                    Direction.NORTH
            ).orElse(null);

            if (handler != null && handler.canReceive()) {
                receivers.add(handler);
            }
        }

        if (receivers.isEmpty()) {
            return;
        }

        int output = Math.min(
                energy / receivers.size(),
                MAX_OUTPUT
        );

        output = Math.max(output, 1);

        for (IEnergyStorage receiver : receivers) {
            int received = receiver.receiveEnergy(output, false);

            energyStorage.extractEnergy(received, false);

            if (energyStorage.getEnergyStored() <= 0) {
                return;
            }
        }

        setChanged();
    }

    @Override
    public void updateClient(int tickCount) {
        // No client-side updates are required.
    }

    @Nullable
    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            @Nullable Direction facing) {

        if (capability == ForgeCapabilities.ENERGY) {
            return energyCapability.cast();
        }

        return super.getCapability(capability, facing);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);

        energyStorage.setEnergy(tag.getInt("TransmissionEnergy"));
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);

        tag.putInt(
                "TransmissionEnergy",
                energyStorage.getEnergyStored()
        );
    }

    @Override
    public void invalidateCaps() {
        super.invalidateCaps();
        energyCapability.invalidate();
    }

    @Override
    public void reviveCaps() {
        super.reviveCaps();
        energyCapability = LazyOptional.of(() -> energyStorage);
    }
}
