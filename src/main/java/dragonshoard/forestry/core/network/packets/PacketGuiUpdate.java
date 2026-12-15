
package dragonshoard.forestry.core.network.packets;

import java.io.IOException;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.core.ILocatable;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.IStreamableGui;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;

public class PacketGuiUpdate extends ForestryPacket implements IForestryPacketClient {

    private final boolean containerTarget;

    @Nullable
    private final BlockPos pos;

    private final int containerId;

    private final IStreamableGui guiData;

    /**
     * Creates a GUI update targeting a block entity.
     */
    public <T extends IStreamableGui & ILocatable> PacketGuiUpdate(T guiDataTile) {
        this.containerTarget = false;
        this.pos = guiDataTile.getCoordinates();
        this.containerId = -1;
        this.guiData = guiDataTile;
    }

    /**
     * Creates a GUI update targeting an open container menu.
     */
    public PacketGuiUpdate(AbstractContainerMenu menu, IStreamableGui guiData) {
        this.containerTarget = true;
        this.pos = null;
        this.containerId = menu.containerId;
        this.guiData = guiData;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBoolean(containerTarget);

        if (containerTarget) {
            data.writeVarInt(containerId);
        } else {
            data.writeBlockPos(pos);
        }

        guiData.writeGuiData(data);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_UPDATE;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player)
                throws IOException {

            boolean containerTarget = data.readBoolean();

            if (containerTarget) {
                int containerId = data.readVarInt();
                AbstractContainerMenu menu = player.containerMenu;

                if (menu.containerId == containerId
                        && menu instanceof IStreamableGui streamableGui) {
                    streamableGui.readGuiData(data);
                }

                return;
            }

            BlockPos pos = data.readBlockPos();

            IStreamableGui tile = CoreBlockEntityUtil.getTile(
                    player.level(),
                    pos,
                    IStreamableGui.class
            );

            if (tile != null) {
                tile.readGuiData(data);
            }
        }
    }
}
