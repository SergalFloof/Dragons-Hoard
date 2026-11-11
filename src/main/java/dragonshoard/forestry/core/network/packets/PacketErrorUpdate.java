package dragonshoard.forestry.core.network.packets;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import dragonshoard.forestry.api.core.IErrorLogic;
import dragonshoard.forestry.api.core.IErrorLogicSource;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.core.tiles.TileUtil;

public class PacketErrorUpdate extends ForestryPacket implements IForestryPacketClient {
    private final BlockPos pos;
    private final IErrorLogic errorLogic;

    public PacketErrorUpdate(BlockEntity tile, IErrorLogicSource errorLogicSource) {
        this.pos = tile.getBlockPos();
        this.errorLogic = errorLogicSource.getErrorLogic();
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(this.pos);
        this.errorLogic.writeData(data);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.ERROR_UPDATE;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {
        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            Level level = player.level();

            TileUtil.actOnTile(
                level,
                pos,
                IErrorLogicSource.class,
                errorSourceTile -> {
                    IErrorLogic errorLogic = errorSourceTile.getErrorLogic();
                    errorLogic.readData(data);
                }
            );
        }
    }
}