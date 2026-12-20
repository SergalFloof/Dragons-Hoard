
package dragonshoard.arboretum.apiculture.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.api.multiblock.IMultiblockComponent;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.core.world.CoreBlockEntityUtil;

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

            CoreBlockEntityUtil.actOnTile(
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
