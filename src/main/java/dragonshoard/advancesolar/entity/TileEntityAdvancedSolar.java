package dragonshoard.advancesolar.entity;


import dragonshoard.advancesolar.util.SolarPanelType;
import dragonshoard.registry.AE2;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityAdvancedSolar extends TileEntitySolarPanel {

	public TileEntityAdvancedSolar(BlockPos pos, BlockState state) {
		super(
				AE2.BE_ADVANCED_SOLAR_PANEL.get(),
				pos,
				state,
				SolarPanelType.ADVANCED);
	}
}