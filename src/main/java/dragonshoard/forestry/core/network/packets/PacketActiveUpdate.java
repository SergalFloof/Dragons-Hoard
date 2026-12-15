
package dragonshoard.forestry.core.network.packets;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.multiblock.IMultiblockComponent;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.tiles.IActivatable;

public class PacketActiveUpdate extends ForestryPacket implements IForestryPacketClient {
    private final BlockPos pos;
    private final boolean active;

    public PacketActiveUpdate(IActivatable tile) {
        this.pos = tile.getCoordinates();
        this.active = tile.isActive();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.TILE_FORESTRY_ACTIVE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeBoolean(active);
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            boolean active = data.readBoolean();

            ClientLevel level = Minecraft.getInstance().level;

            if (level == null) {
                return;
            }

            BlockEntity tile = CoreBlockEntityUtil.getTile(level, pos);

            if (tile instanceof IActivatable activatable) {
                activatable.setActive(active);
            }

            if (tile instanceof IMultiblockComponent component) {
                if (component.getMultiblockLogic().isConnected()) {
                    Object controller = component.getMultiblockLogic().getController();

                    if (controller instanceof IActivatable activatable) {
                        activatable.setActive(active);
                    }
                }
            }
        }
    }
}
