package dragonshoard.block.entity.solar;



import dragonshoard.registry.AE2;
import dragonshoard.util.SolarPanelType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class TileEntityBasicSolar extends TileEntitySolarPanel {

    public TileEntityBasicSolar(BlockPos pos, BlockState state) {
        super(
                AE2.BE_BASIC_SOLAR_PANEL.get(),
                pos,
                state,
                SolarPanelType.BASIC);
    }
}