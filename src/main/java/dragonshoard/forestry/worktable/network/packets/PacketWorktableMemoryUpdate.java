package dragonshoard.forestry.worktable.network.packets;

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
import dragonshoard.forestry.worktable.recipes.RecipeMemory;
import dragonshoard.forestry.worktable.tiles.TileWorktable;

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

            TileWorktable tile = CoreBlockEntityUtil.getTile(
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