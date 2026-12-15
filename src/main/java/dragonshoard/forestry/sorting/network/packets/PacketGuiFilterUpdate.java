
package dragonshoard.forestry.sorting.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.api.genetics.GeneticCapabilities;
import dragonshoard.forestry.api.genetics.IFilterLogic;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.sorting.tiles.IFilterContainer;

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
