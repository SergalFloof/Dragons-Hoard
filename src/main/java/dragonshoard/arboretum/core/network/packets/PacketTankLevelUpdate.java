
package dragonshoard.arboretum.core.network.packets;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.fluids.ITankManager;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.tiles.ILiquidTankTile;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketTankLevelUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final int tankIndex;

    @Nullable
    private final FluidStack contents;

    public PacketTankLevelUpdate(
            ILiquidTankTile tileEntity,
            int tankIndex,
            @Nullable FluidStack contents
    ) {
        this.pos = tileEntity.getCoordinates();
        this.tankIndex = tankIndex;
        this.contents = contents == null ? FluidStack.EMPTY : contents.copy();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.TANK_LEVEL_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeVarInt(tankIndex);
        data.writeFluidStack(contents);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            int tankIndex = data.readVarInt();
            FluidStack contents = data.readFluidStack();

            Level level = player.level();

            CoreBlockEntityUtil.actOnTile(
                    level,
                    pos,
                    ILiquidTankTile.class,
                    tile -> {
                        ITankManager tankManager = tile.getTankManager();
                        tankManager.processTankUpdate(tankIndex, contents);
                    }
            );
        }
    }
}
