
package dragonshoard.arboretum.factory.machines.nursery;

import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.TileEntityMachine;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.factory.FactoryMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class Nursery {

    public static final int SLOT_CATERPILLAR = 0;

    public static class PackageNursery
    extends FactoryMachine.PackageFactoryMachine {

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
