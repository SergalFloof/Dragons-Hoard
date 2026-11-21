package dragonshoard.binnie.extrabees.machines;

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
import dragonshoard.forestry.core.machines.Machine;
import dragonshoard.forestry.core.machines.MachineComponent;
import dragonshoard.forestry.core.machines.MachinePackage;
import dragonshoard.forestry.core.machines.component.IInteraction;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

import java.util.function.Supplier;

public enum ExtraBeeMachines implements IMachineType {
	MUTATOR(AlvearyMutator::new),
	FRAME(AlvearyFrame::new),
	RAIN_SHIELD(AlvearyRainShield::new),
	LIGHTING(AlvearyLighting::new),
	STIMULATOR(AlvearyStimulator::new),
	HATCHERY(AlvearyHatchery::new),
	TRANSMISSION(AlvearyTransmission::new);

	private final Supplier<MachinePackage> supplier;

	ExtraBeeMachines(Supplier<MachinePackage> supplier) {
		this.supplier = supplier;
	}

	public ItemStack get(final int size) {
		return new ItemStack(ModuleAlveary.blockAlveary, size, this.ordinal());
	}

	@Override
	public Supplier<MachinePackage> getSupplier() {
		return supplier;
	}

	public static class ComponentExtraBeeGUI extends MachineComponent implements IInteraction.RightClick {
		ExtraBeesGUID id;

		public ComponentExtraBeeGUI(final Machine machine, final ExtraBeesGUID id) {
			super(machine);
			this.id = id;
		}

		@Override
		public void onRightClick(World world, BlockPos pos, IBlockState state, EntityPlayer player, EnumHand hand, EnumFacing facing, float hitX, float hitY, float hitZ) {
			if (!player.isSneaking()) {
				ExtraBees.proxy.openGui(this.id, player, pos);
			}
		}
	}

	public abstract static class AlvearyPackage extends MachinePackage {

		public AlvearyPackage(final String id) {
			super(id);
		}

		@Override
		public TileEntity createTileEntity() {
			return new TileExtraBeeAlveary(this);
		}
	}
}
