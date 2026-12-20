
package dragonshoard.arboretum.core.network.packets;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.tiles.TileForestry;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.core.world.IItemStackDisplay;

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

            CoreBlockEntityUtil.actOnTile(
                    player.level(),
                    pos,
                    IItemStackDisplay.class,
                    tile -> tile.handleItemStackForDisplay(itemStack)
            );
        }
    }
}