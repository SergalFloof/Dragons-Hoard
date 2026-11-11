
package forestry.sorting.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;

import forestry.api.genetics.AlleleManager;
import forestry.api.genetics.GeneticCapabilities;
import forestry.api.genetics.IFilterLogic;
import forestry.api.genetics.IFilterRuleType;
import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketHandlerServer;
import forestry.core.network.IForestryPacketServer;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdServer;
import forestry.core.tiles.TileUtil;

public class PacketFilterChangeRule extends ForestryPacket
        implements IForestryPacketServer {

    private final BlockPos pos;
    private final Direction facing;
    private final IFilterRuleType rule;

    public PacketFilterChangeRule(
            BlockPos pos,
            Direction facing,
            IFilterRuleType rule) {

        this.pos = pos;
        this.facing = facing;
        this.rule = rule;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeShort(facing.get3DDataValue());
        data.writeShort(AlleleManager.filterRegistry.getId(rule));
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.FILTER_CHANGE_RULE;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player) {

            BlockPos pos = data.readBlockPos();
            Direction facing =
                    Direction.from3DDataValue(data.readShort());

            IFilterRuleType rule =
                    AlleleManager.filterRegistry.getRuleOrDefault(
                            data.readShort()
                    );

            IFilterLogic logic = TileUtil.getInterface(
                    player.level(),
                    pos,
                    GeneticCapabilities.FILTER_LOGIC,
                    null
            );

            if (logic != null && logic.setRule(facing, rule)) {
                logic.getNetworkHandler().sendToPlayers(
                        logic,
                        player.serverLevel(),
                        player
                );
            }
        }
    }
}
