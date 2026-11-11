
package forestry.factory.network.packets;

import java.io.IOException;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;

import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;
import forestry.core.tiles.TileBase;
import forestry.core.tiles.TileUtil;
import forestry.factory.tiles.TileCarpenter;
import forestry.factory.tiles.TileFabricator;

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

            BlockEntity tile = TileUtil.getTile(minecraft.level, pos);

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
