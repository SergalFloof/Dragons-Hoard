
package forestry.core.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;
import forestry.core.tiles.IItemStackDisplay;
import forestry.core.tiles.TileForestry;
import forestry.core.tiles.TileUtil;

public class PacketItemStackDisplay extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final ItemStack itemStack;

    public <T extends TileForestry & IItemStackDisplay> PacketItemStackDisplay(
            T tile,
            ItemStack itemStack
    ) {
        this.pos = tile.getBlockPos();
        this.itemStack = itemStack.copy();
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeItem(itemStack);
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.ITEMSTACK_DISPLAY;
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(PacketBufferForestry data, Player player) {
            BlockPos pos = data.readBlockPos();
            ItemStack itemStack = data.readItem();

            TileUtil.actOnTile(
                    player.level(),
                    pos,
                    IItemStackDisplay.class,
                    tile -> tile.handleItemStackForDisplay(itemStack)
            );
        }
    }
}