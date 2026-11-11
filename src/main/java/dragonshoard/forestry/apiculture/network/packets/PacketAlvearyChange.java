
package forestry.apiculture.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import forestry.api.multiblock.IMultiblockComponent;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;
import forestry.core.tiles.TileUtil;

public class PacketAlvearyChange extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos controllerPos;

    public PacketAlvearyChange(BlockPos controllerPos) {
        this.controllerPos = controllerPos;
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.ALVERAY_CONTROLLER_CHANGE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(controllerPos);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();

            ClientLevel level = Minecraft.getInstance().level;

            if (level == null) {
                return;
            }

            TileUtil.actOnTile(
                    level,
                    pos,
                    IMultiblockComponent.class,
                    tile -> {
                        if (tile.getMultiblockLogic().getController() != null) {
                            tile.getMultiblockLogic()
                                    .getController()
                                    .reassemble();
                        }
                    }
            );
        }
    }
}
