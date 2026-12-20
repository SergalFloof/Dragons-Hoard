
package dragonshoard.arboretum.farming.tiles;

import java.io.IOException;

import dragonshoard.arboretum.api.multiblock.IMultiblockController;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.farming.blocks.BlockFarm;
import dragonshoard.arboretum.farming.blocks.EnumFarmBlockType;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.state.BlockState;

public class TileFarmPlain extends TileFarm {

    public TileFarmPlain(
            net.minecraft.world.level.block.entity.BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void onMachineAssembled(
            IMultiblockController multiblockController,
            BlockPos minCoord,
            BlockPos maxCoord) {
        super.onMachineAssembled(multiblockController, minCoord, maxCoord);

        // Mark the bottom structural layer as band blocks.
        int bandY = maxCoord.getY() - 1;
        if (getBlockPos().getY() == bandY && level != null) {
            BlockState bandState = getBlockState()
                    .setValue(BlockFarm.META, EnumFarmBlockType.BAND);
            level.setBlock(getBlockPos(), bandState, 2);
        }
    }

    @Override
    public void onMachineBroken() {
        super.onMachineBroken();

        // Restore the block to its plain variant.
        if (level != null && !level.isClientSide) {
            BlockState plainState = getBlockState()
                    .setValue(BlockFarm.META, EnumFarmBlockType.PLAIN);
            level.setBlock(getBlockPos(), plainState, 2);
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
