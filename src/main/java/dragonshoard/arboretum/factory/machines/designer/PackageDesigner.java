
package dragonshoard.arboretum.factory.machines.designer;

import dragonshoard.arboretum.api.design.IDesignerType;
import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.design.gui.ComponentDesignerRecipe;
import dragonshoard.arboretum.design.gui.DesignerSlots;
import dragonshoard.arboretum.design.gui.SlotValidatorDesignAdhesive;
import dragonshoard.arboretum.design.gui.SlotValidatorDesignMaterial;
import dragonshoard.arboretum.factory.gui.FactoryGUI;
import dragonshoard.arboretum.factory.machines.ComponentFactoryGUI;

public final class PackageDesigner extends MachinePackage
        implements IMachineInformation {

    private final IDesignerType type;

    public PackageDesigner(final IDesignerType type) {
        super(type.getName());
        this.type = type;
    }

    @Override
    public void createMachine(final Machine machine) {
    	new ComponentFactoryGUI(machine, FactoryGUI.WOODWORKER);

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
