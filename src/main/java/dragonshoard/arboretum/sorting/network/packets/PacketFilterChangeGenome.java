
package dragonshoard.arboretum.sorting.network.packets;

import javax.annotation.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.GeneticCapabilities;
import dragonshoard.arboretum.api.genetics.IAllele;
import dragonshoard.arboretum.api.genetics.IFilterLogic;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketFilterChangeGenome extends ForestryPacket
        implements IForestryPacketServer {

    private final BlockPos pos;
    private final Direction facing;
    private final short index;
    private final boolean active;

    @Nullable
    private final IAllele allele;

    public PacketFilterChangeGenome(
            BlockPos pos,
            Direction facing,
            short index,
            boolean active,
            @Nullable IAllele allele) {

        this.pos = pos;
        this.facing = facing;
        this.index = index;
        this.active = active;
        this.allele = allele;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeShort(facing.get3DDataValue());
        data.writeShort(index);
        data.writeBoolean(active);

        if (allele != null) {
            data.writeBoolean(true);
            data.writeUtf(allele.getUID());
        } else {
            data.writeBoolean(false);
        }
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.FILTER_CHANGE_GENOME;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player) {

            BlockPos pos = data.readBlockPos();
            Direction facing = Direction.from3DDataValue(data.readShort());
            short index = data.readShort();
            boolean active = data.readBoolean();

            IAllele allele = data.readBoolean()
                    ? AlleleManager.alleleRegistry.getAllele(data.readString())
                    : null;

            IFilterLogic logic = CoreBlockEntityUtil.getInterface(
                    player.level(),
                    pos,
                    GeneticCapabilities.FILTER_LOGIC,
                    null
            );

            if (logic != null
                    && logic.setGenomeFilter(facing, index, active, allele)) {

                logic.getNetworkHandler().sendToPlayers(
                        logic,
                        player.serverLevel(),
                        player
                );
            }
        }
    }
}
