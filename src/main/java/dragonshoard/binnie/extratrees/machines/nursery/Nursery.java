
package dragonshoard.binnie.extratrees.machines.nursery;

import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class Nursery {

    public static final int SLOT_CATERPILLAR = 0;

    public static class PackageNursery
            extends ExtraTreeMachine.PackageExtraTreeMachine {

        public PackageNursery() {
            super("nursery");
        }

        @Override
        public void createMachine(final Machine machine) {
            final ComponentInventorySlots inventory =
                    new ComponentInventorySlots(machine);

            inventory.addSlot(
                    SLOT_CATERPILLAR,
                    getSlotRL("caterpillar")
            );
        }

        @Override
        public TileEntityMachine createTileEntity(
                final BlockEntityType<?> type,
                final BlockPos pos,
                final BlockState state
        ) {
            return new TileEntityNursery(type, pos, state);
        }
    }
}
