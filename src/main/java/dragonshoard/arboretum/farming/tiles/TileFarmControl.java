
package dragonshoard.arboretum.farming.tiles;

import java.io.IOException;

import dragonshoard.arboretum.api.farming.DefaultFarmListener;
import dragonshoard.arboretum.api.farming.FarmDirection;
import dragonshoard.arboretum.api.farming.IFarmListener;
import dragonshoard.arboretum.api.farming.IFarmLogic;
import dragonshoard.arboretum.api.multiblock.IFarmComponent;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.farming.blocks.BlockFarm;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class TileFarmControl extends TileFarm implements IFarmComponent.Listener {

    private final IFarmListener farmListener;

    public TileFarmControl(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);
        this.farmListener = new ControlFarmListener(this);
    }

    @Override
    public IFarmListener getFarmListener() {
        return farmListener;
    }

    private static class ControlFarmListener extends DefaultFarmListener {
        private static final Direction[] VERTICAL_DIRECTIONS = {
                Direction.UP,
                Direction.DOWN
        };

        private final TileFarmControl tile;

        private ControlFarmListener(TileFarmControl tile) {
            this.tile = tile;
        }

        @Override
        public boolean cancelTask(IFarmLogic logic, FarmDirection direction) {
            Level level = tile.getLevel();
            if (level == null) {
                return false;
            }

            BlockPos pos = tile.getBlockPos();

            for (Direction facing : new Direction[] {
                    Direction.UP,
                    Direction.DOWN,
                    direction.getFacing()
            }) {
                BlockPos neighborPos = pos.relative(facing);
                BlockState neighborState = level.getBlockState(neighborPos);

                if (!(neighborState.getBlock() instanceof BlockFarm)
                        && level.getSignal(pos, facing) > 0) {
                    return true;
                }
            }

            return false;
        }
    }

	@Override
	public void writeGuiData(PacketBufferForestry data) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void readGuiData(PacketBufferForestry data) throws IOException {
		// TODO Auto-generated method stub
		
	}
}
