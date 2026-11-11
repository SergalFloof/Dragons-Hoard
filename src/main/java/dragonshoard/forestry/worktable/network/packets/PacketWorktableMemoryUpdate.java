package forestry.worktable.network.packets;

import java.io.IOException;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import forestry.core.network.ForestryPacket;
import forestry.core.network.IForestryPacketClient;
import forestry.core.network.IForestryPacketHandlerClient;
import forestry.core.network.PacketBufferForestry;
import forestry.core.network.PacketIdClient;
import forestry.core.tiles.TileUtil;
import forestry.worktable.recipes.RecipeMemory;
import forestry.worktable.tiles.TileWorktable;

public class PacketWorktableMemoryUpdate
        extends ForestryPacket implements IForestryPacketClient {

    private final BlockPos pos;
    private final RecipeMemory recipeMemory;

    public PacketWorktableMemoryUpdate(TileWorktable worktable) {
        this.pos = worktable.getBlockPos();
        this.recipeMemory = worktable.getMemory();
    }

    @Override
    public PacketIdClient getPacketId() {
        return PacketIdClient.WORKTABLE_MEMORY_UPDATE;
    }

    @Override
    protected void writeData(PacketBufferForestry data) {
        data.writeBlockPos(pos);
        recipeMemory.writeData(data);
    }

    @OnlyIn(Dist.CLIENT)
    public static class Handler implements IForestryPacketHandlerClient {

        @Override
        public void onPacketData(
                PacketBufferForestry data,
                Player player
        ) throws IOException {
            BlockPos pos = data.readBlockPos();

            TileWorktable tile = TileUtil.getTile(
                    player.level(),
                    pos,
                    TileWorktable.class
            );

            if (tile != null) {
                tile.getMemory().readData(data);
            }
        }
    }
}