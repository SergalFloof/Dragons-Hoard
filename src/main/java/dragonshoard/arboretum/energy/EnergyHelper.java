
package dragonshoard.arboretum.energy;

import javax.annotation.Nullable;

import dragonshoard.arboretum.api.core.ForestryAPI;
import dragonshoard.arboretum.core.tiles.TileEngine;
import net.minecraft.util.Mth;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

public class EnergyHelper {

    /**
     * Scales an energy value according to the active difficulty settings.
     */
    public static int scaleForDifficulty(int energyValue) {
        float energyModifier = ForestryAPI.activeMode
                .getFloatSetting("energy.demand.modifier");

        return Mth.floor(energyValue * energyModifier + 0.5F);
    }

    /**
     * Consumes one work cycle's worth of energy.
     *
     * @return true if the energy to do work was consumed
     */
    public static boolean consumeEnergyToDoWork(
            EnergyManager energyManager,
            int ticksPerWorkCycle,
            int energyPerWorkCycle) {

        if (energyPerWorkCycle == 0) {
            return true;
        }

        if (ticksPerWorkCycle <= 0) {
            return false;
        }

        int energyPerCycle = (int) Math.ceil(
                energyPerWorkCycle / (float) ticksPerWorkCycle
        );

        if (energyManager.getEnergyStored() < energyPerCycle) {
            return false;
        }

        energyManager.drainEnergy(energyPerCycle);
        return true;
    }

    /**
     * Sends as much energy as possible to the tile in the specified direction.
     *
     * @return amount sent
     */
    public static int sendEnergy(
            EnergyManager energyManager,
            Direction orientation,
            @Nullable BlockEntity tile) {

        return sendEnergy(
                energyManager,
                orientation,
                tile,
                Integer.MAX_VALUE,
                false
        );
    }

    /**
     * Sends energy to the tile in the specified direction.
     *
     * @param amount maximum amount to send
     * @param simulate whether to simulate the transfer
     * @return amount sent
     */
    public static int sendEnergy(
            EnergyManager energyManager,
            Direction orientation,
            @Nullable BlockEntity tile,
            int amount,
            boolean simulate) {

        if (amount <= 0 || tile == null) {
            return 0;
        }

        int extractable = energyManager.extractEnergy(amount, true);

        if (extractable <= 0) {
            return 0;
        }

        Direction side = orientation.getOpposite();

        int sent = sendEnergyToTile(
                tile,
                side,
                extractable,
                simulate
        );

        energyManager.extractEnergy(sent, simulate);

        return sent;
    }

    /**
     * Transfers energy into another block entity.
     */
    private static int sendEnergyToTile(
            BlockEntity tile,
            Direction side,
            int extractable,
            boolean simulate) {

        if (tile instanceof TileEngine receptor) {
            return receptor.getEnergyManager().receiveEnergy(
                    extractable,
                    simulate
            );
        }

        IEnergyStorage energyStorage = tile
                .getCapability(ForgeCapabilities.ENERGY, side)
                .resolve()
                .orElse(null);

        if (energyStorage == null || !energyStorage.canReceive()) {
            return 0;
        }

        return energyStorage.receiveEnergy(extractable, simulate);
    }

    /**
     * Checks whether energy can be transferred to the target tile.
     */
    public static boolean canSendEnergy(
            EnergyManager energyManager,
            Direction orientation,
            @Nullable BlockEntity tile) {

        return sendEnergy(
                energyManager,
                orientation,
                tile,
                Integer.MAX_VALUE,
                true
        ) > 0;
    }

    /**
     * Checks whether a tile can receive energy from this direction,
     * or whether it is another Forestry engine.
     */
    public static boolean isEnergyReceiverOrEngine(
            Direction side,
            @Nullable BlockEntity tile) {

        if (tile == null) {
            return false;
        }

        if (tile instanceof TileEngine) {
            return true;
        }

        IEnergyStorage energyStorage = tile
                .getCapability(ForgeCapabilities.ENERGY, side)
                .resolve()
                .orElse(null);

        return energyStorage != null && energyStorage.canReceive();
    }
}
