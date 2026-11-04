package dragonshoard.advancesolar.entity;


import dragonshoard.advancesolar.util.SolarPanelType;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityQuantumSolar extends TileEntitySolarPanel {
	public TileEntityQuantumSolar(BlockPos pos, BlockState state) {
		super(AE2.BE_QUANTUM_SOLAR_PANEL.get(), pos, state, SolarPanelType.QUANTUM);
	}
}
