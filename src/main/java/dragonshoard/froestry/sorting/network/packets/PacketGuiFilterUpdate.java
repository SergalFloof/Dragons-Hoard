
package forestry.sorting.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import forestry.api.genetics.GeneticCapabilities;
import forestry.api.genetics.IFilterLogic;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;
import forestry.core.tiles.TileUtil;
import forestry.sorting.tiles.IFilterContainer;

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

            IFilterLogic logic = TileUtil.getInterface(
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
