
package dragonshoard.arboretum.factory.network.packets;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import dragonshoard.arboretum.core.network.ForestryPacket;
import dragonshoard.arboretum.core.network.IForestryPacketClient;
import dragonshoard.arboretum.core.network.IForestryPacketHandlerClient;
import dragonshoard.arboretum.core.network.PacketBufferForestry;
import dragonshoard.arboretum.core.network.PacketIdClient;
import dragonshoard.arboretum.core.tiles.TileBase;
import dragonshoard.arboretum.factory.tiles.TileCarpenter;
import dragonshoard.arboretum.factory.tiles.TileFabricator;
import dragonshoard.core.world.CoreBlockEntityUtil;

public class PacketRecipeTransferUpdate extends ForestryPacket
        implements IForestryPacketClient {

    private final BlockPos pos;
    private final NonNullList<ItemStack> craftingInventory;

    public PacketRecipeTransferUpdate(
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
    public PacketIdClient getPacketId() {
        return PacketIdClient.RECIPE_TRANSFER_UPDATE;
    }

    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player
        ) throws IOException {
            BlockPos pos = data.readBlockPos();
            NonNullList<ItemStack> craftingInventory = data.readItemStacks();

            Minecraft minecraft = Minecraft.getInstance();
            if (minecraft.level == null) {
                return;
            }

            BlockEntity tile = CoreBlockEntityUtil.getTile(minecraft.level, pos);

            if (tile instanceof TileCarpenter carpenter) {
                int index = 0;

                for (ItemStack stack : craftingInventory) {
                    carpenter.getCraftingInventory().setItem(index, stack);
                    index++;
                }

            } else if (tile instanceof TileFabricator fabricator) {
                int index = 0;

                for (ItemStack stack : craftingInventory) {
                    fabricator.getCraftingInventory().setItem(index, stack);
                    index++;
                }
            }
        }
    }
}
