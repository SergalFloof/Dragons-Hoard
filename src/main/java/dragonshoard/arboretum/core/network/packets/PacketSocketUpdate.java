
package dragonshoard.arboretum.core.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.circuits.ISocketable;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketSocketUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final NonNullList<ItemStack> itemStacks;

    public <T extends BlockEntity & ISocketable> PacketSocketUpdate(T tile) {
        this.pos = tile.getBlockPos();

        this.itemStacks =
                NonNullList.withSize(tile.getSocketCount(), ItemStack.EMPTY);

        for (int i = 0; i < tile.getSocketCount(); i++) {
            this.itemStacks.set(i, tile.getSocket(i).copy());
        }
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.SOCKET_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeItemStacks(itemStacks);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            NonNullList<ItemStack> itemStacks = data.readItemStacks();

            Level level = player.level();

            CoreBlockEntityUtil.actOnTile(
                    level,
                    pos,
                    ISocketable.class,
                    socketable -> {
                        int count = Math.min(
                                itemStacks.size(),
                                socketable.getSocketCount()
                        );

                        for (int i = 0; i < count; i++) {
                            socketable.setSocket(i, itemStacks.get(i));
                        }
                    }
            );
        }
    }
}
