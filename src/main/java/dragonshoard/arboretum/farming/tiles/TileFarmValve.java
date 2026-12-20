
package dragonshoard.arboretum.farming.tiles;

import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;

public class TileFarmValve extends TileFarm implements ILiquidTankTile {

    public TileFarmValve(
            BlockEntityType<?> type,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);
    }

    @Override
    public ITankManager getTankManager() {
        if (getMultiblockLogic().getController() == null) {
            return null;
        }

        return getMultiblockLogic().getController().getTankManager();
    }

    @Override
    public <T> LazyOptional<T> getCapability(
            Capability<T> capability,
            Direction side) {
        if (capability == ForgeCapabilities.FLUID_HANDLER) {
            return LazyOptional.of(this::getTankManager).cast();
        }

        return super.getCapability(capability, side);
    } 
@Override
    public void readGuiData(PacketBufferForestry data) {
    }

    @Override
    public void writeGuiData(PacketBufferForestry data) {
    }
}
