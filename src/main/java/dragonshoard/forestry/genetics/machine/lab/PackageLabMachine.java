package dragonshoard.forestry.genetics.machine.lab;

import static dragonshoard.forestry.core.config.Constants.GENETICS_MOD_ID;

import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.TileEntityMachine;
import dragonshoard.forestry.core.machines.TileEntityTESRMachine;
import dragonshoard.forestry.core.machines.inventory.ComponentInventorySlots;
import dragonshoard.forestry.genetics.machine.GeneticMachine;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;


public class PackageLabMachine extends GeneticMachine.PackageGeneticBase {
	public PackageLabMachine() {
		super("lab_machine", 16777215);
	}

	@Override
	public void createMachine(final Machine machine) {
		new ComponentGUIHolder(machine);
		new LabFX(machine);
		ComponentInventorySlots inventory = new ComponentInventorySlots(machine);
		inventory.addSlot(0, new ResourceLocation(GENETICS_MOD_ID, "lab_display"));
	}

	@Override
	public BlockEntity createTileEntity() {
	    return null;
	}

	@Override
	public TileEntityMachine createTileEntity(
	        BlockEntityType<?> type,
	        BlockPos pos,
	        BlockState state
	) {
	    return new TileEntityTESRMachine(type, pos, state);
	}
}
