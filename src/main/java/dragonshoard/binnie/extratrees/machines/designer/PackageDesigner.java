
package dragonshoard.binnie.extratrees.machines.designer;

import dragonshoard.binnie.extratrees.gui.ExtraTreesGUID;
import dragonshoard.binnie.extratrees.machines.ExtraTreeMachine;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.design.gui.ComponentDesignerRecipe;
import dragonshoard.forestry.design.gui.DesignerSlots;
import dragonshoard.forestry.design.gui.SlotValidatorDesignAdhesive;
import dragonshoard.forestry.design.gui.SlotValidatorDesignMaterial;

public final class PackageDesigner extends MachinePackage
        implements IMachineInformation {

    private final IDesignerType type;

    public PackageDesigner(final IDesignerType type) {
        super(type.getName());
        this.type = type;
    }

    @Override
    public void createMachine(final Machine machine) {
        new ExtraTreeMachine.ComponentExtraTreeGUI(
                machine,
                ExtraTreesGUID.WOODWORKER
        );

        final ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        inventory.addSlot(
                DesignerSlots.ADHESIVE_SLOT,
                getSlotRL("polish")
        ).setValidator(new SlotValidatorDesignAdhesive(this.type));

        inventory.addSlot(
                DesignerSlots.DESIGN_SLOT_1,
                getSlotRL("wood")
        ).setValidator(new SlotValidatorDesignMaterial(this.type));

        inventory.addSlot(
                DesignerSlots.DESIGN_SLOT_2,
                getSlotRL("wood")
        ).setValidator(new SlotValidatorDesignMaterial(this.type));

        new ComponentDesignerRecipe(machine, this.type);
    }
}
