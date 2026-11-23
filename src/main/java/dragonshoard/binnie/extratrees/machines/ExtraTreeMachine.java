
package dragonshoard.binnie.extratrees.machines;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.machines.IMachineType;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.component.IInteraction;
import dragonshoard.forestry.core.machines.ItemMachine;

import dragonshoard.binnie.extratrees.ExtraTrees;
import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.brewery.BreweryMachine;
import dragonshoard.binnie.extratrees.machines.designer.DesignerType;
import dragonshoard.binnie.extratrees.machines.designer.PackageDesigner;
import dragonshoard.binnie.extratrees.machines.distillery.DistilleryMachine;
import dragonshoard.binnie.extratrees.machines.fruitpress.FruitPressMachine;
import dragonshoard.binnie.extratrees.machines.lumbermill.LumbermillMachine;
import dragonshoard.binnie.extratrees.machines.nursery.Nursery;
import dragonshoard.binnie.extratrees.modules.ModuleMachine;

import dragonshoard.forestry.api.core.ForestryAPI;
import dragonshoard.forestry.core.modules.ExtraTreesModuleUIDs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public enum ExtraTreeMachine implements IMachineType {

    Lumbermill(LumbermillMachine::new),

    Woodworker(() -> {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.CARPENTRY
        )) {
            return new PackageDesigner(DesignerType.Woodworker);
        }
        return null;
    }),

    Panelworker(() -> {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.CARPENTRY
        )) {
            return new PackageDesigner(DesignerType.Panelworker);
        }
        return null;
    }),

    Nursery(Nursery.PackageNursery::new),

    Press(FruitPressMachine::new),

    BREWERY(BreweryMachine::new),

    Distillery(DistilleryMachine::new),

    Glassworker(() -> {
        if (ForestryAPI.moduleManager.isModuleEnabled(
                Constants.EXTRA_TREES_MOD_ID,
                ExtraTreesModuleUIDs.CARPENTRY
        )) {
            return new PackageDesigner(DesignerType.GlassWorker);
        }
        return null;
    });

    private final Supplier<MachinePackage> supplier;

    ExtraTreeMachine(final Supplier<MachinePackage> supplier) {
        this.supplier = supplier;
    }

    @Override
    public Supplier<MachinePackage> getSupplier() {
        return this.supplier;
    }

    public ItemStack get(final int count) {
        final ItemStack stack = new ItemStack(
                ModuleMachine.blockMachine,
                count
        );

        ItemMachine.setMachineType(stack, this.ordinal());
        return stack;
    }

    public static class ComponentExtraTreeGUI
            extends MachineComponent
            implements IInteraction.RightClick {

        private final ExtraTreesGUID id;

        public ComponentExtraTreeGUI(
                final Machine machine,
                final ExtraTreesGUID id
        ) {
            super(machine);
            this.id = id;
        }

        @Override
        public void onRightClick(
                final Level world,
                final BlockPos pos,
                final BlockState state,
                final Player player,
                final InteractionHand hand,
                final Direction facing,
                final float hitX,
                final float hitY,
                final float hitZ
        ) {
            if (!player.isShiftKeyDown()) {
                ExtraTrees.proxy.openGui(this.id, player, pos);
            }
        }
    }

    public abstract static class PackageExtraTreeMachine
            extends MachinePackage {

        protected PackageExtraTreeMachine(final String uid) {
            super(uid);
        }
    }
}
