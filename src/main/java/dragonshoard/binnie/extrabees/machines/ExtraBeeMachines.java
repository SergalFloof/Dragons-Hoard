
package dragonshoard.binnie.extrabees.machines;

import java.util.function.Supplier;

import dragonshoard.binnie.extrabees.ExtraBees;
import dragonshoard.binnie.extrabees.gui.ExtraBeesGUID;
import dragonshoard.binnie.extrabees.machines.frame.AlvearyFrame;
import dragonshoard.binnie.extrabees.machines.hatchery.AlvearyHatchery;
import dragonshoard.binnie.extrabees.machines.lighting.AlvearyLighting;
import dragonshoard.binnie.extrabees.machines.mutator.AlvearyMutator;
import dragonshoard.binnie.extrabees.machines.rainshield.AlvearyRainShield;
import dragonshoard.binnie.extrabees.machines.stimulator.AlvearyStimulator;
import dragonshoard.binnie.extrabees.machines.transmission.AlvearyTransmission;
import dragonshoard.binnie.extrabees.modules.ModuleAlveary;

import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.ItemMachine;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.component.IInteraction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public enum ExtraBeeMachines implements IMachineType {

    MUTATOR(AlvearyMutator::new),
    FRAME(AlvearyFrame::new),
    RAIN_SHIELD(AlvearyRainShield::new),
    LIGHTING(AlvearyLighting::new),
    STIMULATOR(AlvearyStimulator::new),
    HATCHERY(AlvearyHatchery::new),
    TRANSMISSION(AlvearyTransmission::new);

    private final Supplier<MachinePackage> supplier;

    ExtraBeeMachines(final Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    public ItemStack get(final int size) {
        ItemStack stack = new ItemStack(ModuleAlveary.blockAlveary, size);
        ItemMachine.setMachineType(stack, this.ordinal());
        return stack;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return this.supplier;
    }

    public static class ComponentExtraBeeGUI extends MachineComponent
            implements IInteraction.RightClick {

        private final ExtraBeesGUID id;

        public ComponentExtraBeeGUI(
                final Machine machine,
                final ExtraBeesGUID id
        ) {
            super(machine);
            this.id = id;
        }

        @Override
        public void onRightClick(
                final Level level,
                final BlockPos pos,
                final BlockState state,
                final Player player,
                final net.minecraft.world.InteractionHand hand,
                final net.minecraft.core.Direction facing,
                final float hitX,
                final float hitY,
                final float hitZ
        ) {
            if (!player.isShiftKeyDown()) {
                ExtraBees.proxy.openGui(this.id, player, pos);
            }
        }
    }

    public abstract static class AlvearyPackage extends MachinePackage {

        public AlvearyPackage(final String id) {
            super(id);
        }

        @Override
        public TileExtraBeeAlveary createTileEntity(
                BlockEntityType<?> type,
                BlockPos pos,
                BlockState state
        ) {
            return new TileExtraBeeAlveary(type, pos, state);
        }
    }
}
