package dragonshoard.forestry.worktable.network.packets;

import javax.annotation.Nullable;
import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import dragonshoard.core.world.CoreBlockEntityUtil;
import dragonshoard.forestry.core.network.ForestryPacket;
import dragonshoard.forestry.core.network.IForestryPacketClient;
import dragonshoard.forestry.core.network.IForestryPacketHandlerClient;
import dragonshoard.forestry.core.network.PacketBufferForestry;
import dragonshoard.forestry.core.network.PacketIdClient;
import dragonshoard.forestry.worktable.recipes.MemorizedRecipe;
import dragonshoard.forestry.worktable.tiles.TileWorktable;

/**
 * Synchronizes the worktable crafting result from server to client.
 */
public class PacketWorktableRecipeUpdate
        extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;

    @Nullable
    private final MemorizedRecipe recipe;

    public PacketWorktableRecipeUpdate(TileWorktable worktable) {
        this.pos = worktable.getBlockPos();
        this.recipe = worktable.getCurrentRecipe();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.WORKTABLE_CRAFTING_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        data.writeStreamable(recipe);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player
        ) throws IOException {
            BlockPos pos = data.readBlockPos();
            MemorizedRecipe recipe =
                    data.readStreamable(MemorizedRecipe::new);

            CoreBlockEntityUtil.actOnTile(
                    player.level(),
                    pos,
                    TileWorktable.class,
                    tile -> tile.setCurrentRecipe(recipe)
            );
        }
    }
}