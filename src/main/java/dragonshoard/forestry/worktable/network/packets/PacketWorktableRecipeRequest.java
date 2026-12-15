package dragonshoard.forestry.worktable.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketHandlerServer;
import dragonshoard.forestry.core.network.IForestryPacketServer;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdServer;
import dragonshoard.forestry.core.utils.NetworkUtil;
import dragonshoard.forestry.worktable.recipes.MemorizedRecipe;
import dragonshoard.forestry.worktable.tiles.TileWorktable;

/**
 * Synchronizes the worktable crafting grid from the client to the server.
 */
public class PacketWorktableRecipeRequest extends ForestryPacket implements IForestryPacketServer {
    private final BlockPos pos;
    private final MemorizedRecipe recipe;

    public PacketWorktableRecipeRequest(TileWorktable worktable, MemorizedRecipe recipe) {
        this.pos = worktable.getBlockPos();
        this.recipe = recipe;
    }

    @Override
    public PacketIdServer getPacketId() {
        return PacketIdServer.WORKTABLE_RECIPE_REQUEST;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        recipe.writeData(data);
    }

    public static class Handler implements IForestryPacketHandlerServer {

        @Override
        public void onPacketData(PacketBufferForestry data, ServerPlayer player)
                throws IOException {
            BlockPos pos = data.readBlockPos();
            MemorizedRecipe recipe = new MemorizedRecipe(data);

            CoreBlockEntityUtil.actOnTile(player.level(), pos, TileWorktable.class, worktable -> {
                worktable.setCurrentRecipe(recipe);

                NetworkUtil.sendNetworkPacket(
                        new PacketWorktableRecipeUpdate(worktable),
                        pos,
                        player.level());
            });
        }
    }
}
