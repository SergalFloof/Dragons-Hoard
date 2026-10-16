package dragonshoard.block.entity.solar;

import dragonshoard.registry.AE2;
import dragonshoard.util.SolarPanelType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityHybridSolar extends TileEntitySolarPanel {
	public TileEntityHybridSolar(BlockPos pos, BlockState state) {
		super(AE2.BE_HYBRID_SOLAR_PANEL.get(), pos, state, SolarPanelType.HYBRID);
	}
}
