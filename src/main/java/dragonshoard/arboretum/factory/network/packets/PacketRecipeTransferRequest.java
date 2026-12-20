
package dragonshoard.arboretum.factory.network.packets;

import java.io.IOException;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerServer;
import dragonshoard.arboretum.core.network.IForestryPacketServer;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdServer;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.core.utils.NetworkUtil;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketRecipeTransferRequest extends ForestryPacket
        implements IForestryPacketServer {

    private final BlockPos pos;
    private final NonNullList<ItemStack> craftingInventory;

    public PacketRecipeTransferRequest(
            TileBase base,
            NonNullList<ItemStack> craftingInventory
    ) {
        this.pos = base.getBlockPos();
        this.craftingInventory = craftingInventory;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeItemStacks(craftingInventory);
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.RECIPE_TRANSFER_REQUEST;
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                ServerPlayer player
        ) throws IOException {
            BlockPos pos = data.readBlockPos();
            NonNullList<ItemStack> craftingInventory = data.readItemStacks();

            BlockEntity tile = CoreBlockEntityUtil.getTile(
                    player.serverLevel(),
                    pos
            );

            if (tile instanceof TileCarpenter carpenter) {
                int index = 0;

                for (ItemStack stack : craftingInventory) {
                    carpenter.getCraftingInventory().setItem(index, stack);
                    index++;
                }

                NetworkUtil.sendNetworkPacket(
                        new PacketRecipeTransferUpdate(carpenter, craftingInventory),
                        pos,
                        player.serverLevel()
                );

            } else if (tile instanceof TileFabricator fabricator) {
                int index = 0;

                for (ItemStack stack : craftingInventory) {
                    fabricator.getCraftingInventory().setItem(index, stack);
                    index++;
                }

                NetworkUtil.sendNetworkPacket(
                        new PacketRecipeTransferUpdate(fabricator, craftingInventory),
                        pos,
                        player.serverLevel()
                );
            }
        }
    }
}
