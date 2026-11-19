package dragonshoard.binnie.botany.machines.designer;

import dragonshoard.binnie.botany.gui.BotanyGUI;
import dragonshoard.binnie.botany.machines.ComponentBotanyGUI;
import dragonshoard.binnie.core.Constants;
import dragonshoard.binnie.core.gui.minecraft.IMachineInformation;
import dragonshoard.binnie.core.machines.Machine;
import dragonshoard.binnie.core.machines.MachinePackage;
import dragonshoard.binnie.core.machines.TileEntityMachine;
import dragonshoard.binnie.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.binnie.core.machines.inventory.InventorySlot;
import dragonshoard.binnie.design.api.IDesignerType;
import dragonshoard.binnie.design.gui.ComponentDesignerRecipe;
import dragonshoard.binnie.design.gui.DesignerSlots;
import dragonshoard.binnie.design.gui.SlotValidatorDesignAdhesive;
import dragonshoard.binnie.design.gui.SlotValidatorDesignMaterial;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ResourceLocation;

public final class PackageDesigner extends MachinePackage implements IMachineInformation {
	private final IDesignerType type;

	public PackageDesigner(final IDesignerType type) {
		super(type.getName());
		this.type = type;
	}

	@Override
	public TileEntity createTileEntity() {
		return new TileEntityMachine(this);
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentBotanyGUI(machine, BotanyGUI.TILEWORKER);
		final ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		InventorySlot mortarSlot = inventory.addSlot(DesignerSlots.ADHESIVE_SLOT, new ResourceLocation(Constants.BOTANY_MOD_ID, "gui.slot.mortar"));
		mortarSlot.setValidator(new SlotValidatorDesignAdhesive(this.type));
		InventorySlot ceramicSlot1 = inventory.addSlot(DesignerSlots.DESIGN_SLOT_1, new ResourceLocation(Constants.BOTANY_MOD_ID, "gui.slot.ceramic"));
		ceramicSlot1.setValidator(new SlotValidatorDesignMaterial(this.type));
		InventorySlot ceramicSlot2 = inventory.addSlot(DesignerSlots.DESIGN_SLOT_2, new ResourceLocation(Constants.BOTANY_MOD_ID, "gui.slot.ceramic"));
		ceramicSlot2.setValidator(new SlotValidatorDesignMaterial(this.type));
		new ComponentDesignerRecipe(machine, this.type);
	}

}
