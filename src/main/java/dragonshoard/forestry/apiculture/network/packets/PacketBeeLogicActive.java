
package dragonshoard.forestry.apiculture.network.packets;

import java.io.IOException;

import dragonshoard.forestry.api.apiculture.IBeeHousing;
import dragonshoard.forestry.api.apiculture.IBeekeepingLogic;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.tiles.TileUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

public class PacketBeeLogicActive extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos tilePos;
    private final IBeekeepingLogic beekeepingLogic;

    public PacketBeeLogicActive(IBeeHousing tile) {
        this.tilePos = tile.getCoordinates();
        this.beekeepingLogic = tile.getBeekeepingLogic();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.BEE_LOGIC_ACTIVE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(tilePos);
        beekeepingLogic.writeData(data);
    }

    public static class Handler implements IForestryPacketHandlerClient {

    	@Override
    	public void onPacketData(PacketBufferForestry data, Player player) throws IOException {
            BlockPos tilePos = data.readBlockPos();

            IBeeHousing beeHousing = TileUtil.getTile(
                    player.level(),
                    tilePos,
                    IBeeHousing.class
            );

            if (beeHousing != null) {
                IBeekeepingLogic beekeepingLogic = beeHousing.getBeekeepingLogic();
                beekeepingLogic.readData(data);
            }
        }
    }
}
