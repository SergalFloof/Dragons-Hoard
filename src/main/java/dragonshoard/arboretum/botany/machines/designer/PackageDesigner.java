package dragonshoard.arboretum.botany.machines.designer;

import dragonshoard.arboretum.api.design.IDesignerType;
import dragonshoard.arboretum.botany.gui.BotanyGUI;
import dragonshoard.arboretum.botany.machines.ComponentBotanyGUI;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.core.gui.minecraft.IMachineInformation;
import dragonshoard.arboretum.core.machines.Machine;
import dragonshoard.arboretum.core.machines.MachinePackage;
import dragonshoard.arboretum.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.arboretum.core.machines.inventory.InventorySlot;
import dragonshoard.arboretum.design.gui.ComponentDesignerRecipe;
import dragonshoard.arboretum.design.gui.DesignerSlots;
import dragonshoard.arboretum.design.gui.SlotValidatorDesignAdhesive;
import dragonshoard.arboretum.design.gui.SlotValidatorDesignMaterial;
import net.minecraft.resources.ResourceLocation;

public final class PackageDesigner extends MachinePackage
        implements IMachineInformation {

    private final IDesignerType type;

    public PackageDesigner(final IDesignerType type) {
        super(type.getName());
        this.type = type;
    }


    @Override
    public void createMachine(final Machine machine) {
        new ComponentBotanyGUI(machine, BotanyGUI.TILEWORKER);

        ComponentInventorySlots inventory =
                new ComponentInventorySlots(machine);

        InventorySlot mortarSlot = inventory.addSlot(
                DesignerSlots.ADHESIVE_SLOT,
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        "gui.slot.mortar"
                )
        );
        mortarSlot.setValidator(new SlotValidatorDesignAdhesive(type));

        InventorySlot ceramicSlot1 = inventory.addSlot(
                DesignerSlots.DESIGN_SLOT_1,
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        "gui.slot.ceramic"
                )
        );
        ceramicSlot1.setValidator(new SlotValidatorDesignMaterial(type));

        InventorySlot ceramicSlot2 = inventory.addSlot(
                DesignerSlots.DESIGN_SLOT_2,
                new ResourceLocation(
                        Constants.BOTANY_MOD_ID,
                        "gui.slot.ceramic"
                )
        );
        ceramicSlot2.setValidator(new SlotValidatorDesignMaterial(type));

        new ComponentDesignerRecipe(machine, type);
    }
}