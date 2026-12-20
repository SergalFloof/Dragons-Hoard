
package dragonshoard.arboretum.arboriculture.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.minecraft.commands.CommandSourceStack;

public class ForestSpawner implements ITreeSpawner {

    @Override
    public boolean spawn(
            CommandSourceStack source,
            String treeName,
            ServerPlayer player
    ) throws CommandSyntaxException {

        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();

        int x = (int) Math.round(player.getX() + 16 * look.x);
        int y = (int) Math.round(player.getY());
        int z = (int) Math.round(player.getZ() + 16 * look.z);

        for (int i = 0; i < 16; i++) {
            int spawnX = x + level.getRandom().nextInt(32) - 16;
            int spawnZ = z + level.getRandom().nextInt(32) - 16;

            BlockPos pos = new BlockPos(spawnX, y, spawnZ);

            var gen = TreeGenHelper.getWorldGen(treeName, player, pos);
            TreeGenHelper.generateTree(gen, level, pos);
        }

        return true;
    }
}
