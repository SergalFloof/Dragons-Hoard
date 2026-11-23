
package dragonshoard.binnie.extrabees.machines.transmission;

import java.util.ArrayList;
import java.util.List;

import dragonshoard.binnie.extrabees.machines.TileExtraBeeAlveary;
import dragonshoard.binnie.extrabees.utils.ComponentBeeModifier;

import dragonshoard.forestry.api.apiculture.IBeeListener;
import dragonshoard.forestry.api.apiculture.IBeeModifier;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.machines.Machine;

import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

public class ComponentTransmission extends ComponentBeeModifier
        implements IBeeModifier, IBeeListener {

    private static final int MAX_OUTPUT = 500;

    public ComponentTransmission(final Machine machine) {
        super(machine);
    }

    @Override
    public void onUpdate() {
        super.onUpdate();

        int energy = this.getUtil()
                .getPoweredMachine()
                .getEnergyStored();

        if (energy == 0) {
            return;
        }

        BlockEntity blockEntity = this.getMachine().getTileEntity();

        if (!(blockEntity instanceof TileExtraBeeAlveary tile)) {
            return;
        }

        final List<IEnergyStorage> handlers = new ArrayList<>();

        for (IMultiblockComponent component : tile.getAlvearyBlocks()) {
            if (!(component instanceof BlockEntity alvearyTile)) {
                continue;
            }

            if (alvearyTile == tile) {
                continue;
            }

            IEnergyStorage handler = alvearyTile.getCapability(
                    ForgeCapabilities.ENERGY,
                    Direction.NORTH
            ).orElse(null);

            if (handler != null) {
                handlers.add(handler);
            }
        }

        if (handlers.isEmpty()) {
            return;
        }

        int output = energy / handlers.size();

        if (output > MAX_OUTPUT) {
            output = MAX_OUTPUT;
        }

        if (output < 1) {
            output = 1;
        }

        for (final IEnergyStorage handler : handlers) {
            final int received = handler.receiveEnergy(output, false);

            this.getUtil()
                    .getPoweredMachine()
                    .receiveEnergy(-received, false);

            energy = this.getUtil()
                    .getPoweredMachine()
                    .getEnergyStored();

            if (energy <= 0) {
                return;
            }
        }
    }
}
