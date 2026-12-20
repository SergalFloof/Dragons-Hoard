
package dragonshoard.arboretum.sorting.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import dragonshoard.arboretum.api.genetics.GeneticCapabilities;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.sorting.tiles.IFilterContainer;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketGuiFilterUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final IFilterLogic logic;

    public PacketGuiFilterUpdate(IFilterContainer container) {
        this.pos = container.getCoordinates();
        this.logic = container.getLogic();
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        logic.writeGuiData(data);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.GUI_UPDATE;
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player) throws IOException {

            BlockPos pos = data.readBlockPos();

            IFilterLogic logic = CoreBlockEntityUtil.getInterface(
                    player.level(),
                    pos,
                    GeneticCapabilities.FILTER_LOGIC,
                    null
            );

            if (logic != null) {
                logic.readGuiData(data);
            }
        }
    }
}
