package dragonshoard.forestry.botany.machines.designer;

import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.gui.minecraft.IMachineInformation;
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.core.machines.inventory.InventorySlot;
import dragonshoard.forestry.design.gui.ComponentDesignerRecipe;
import dragonshoard.forestry.design.gui.DesignerSlots;
import dragonshoard.forestry.design.gui.SlotValidatorDesignAdhesive;
import dragonshoard.forestry.design.gui.SlotValidatorDesignMaterial;
import dragonshoard.forestry.api.design.IDesignerType;
import dragonshoard.forestry.botany.gui.BotanyGUI;
import dragonshoard.forestry.botany.machines.ComponentBotanyGUI;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class PackageDesigner extends MachinePackage
        implements IMachineInformation {

    private final IDesignerType type;

    public PackageDesigner(final IDesignerType type) {
        super(type.getName());
        this.type = type;
    }

    @Override
    public BlockEntity createTileEntity() {
        // The actual BlockEntityType, position, and state are supplied
        // by the block's BlockEntity factory.
        return null;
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