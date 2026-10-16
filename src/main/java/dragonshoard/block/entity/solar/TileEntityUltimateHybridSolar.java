package dragonshoard.block.entity.solar;


import dragonshoard.registry.AE2;
import dragonshoard.util.SolarPanelType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityUltimateHybridSolar extends TileEntitySolarPanel {
	public TileEntityUltimateHybridSolar(BlockPos pos, BlockState state) {
		super(AE2.BE_ULTIMATE_SOLAR_PANEL.get(), pos, state, SolarPanelType.ULTIMATE);
	}
}
