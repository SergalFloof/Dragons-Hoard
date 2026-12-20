
package dragonshoard.arboretum.arboriculture.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import dragonshoard.arboretum.core.commands.SpeciesNotFoundException;
import dragonshoard.arboretum.core.worldgen.WorldGenBase;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import net.minecraft.commands.CommandSourceStack;

public class TreeSpawner implements ITreeSpawner {

    @Override
    public boolean spawn(
            CommandSourceStack source,
            String treeName,
            ServerPlayer player
    ) throws CommandSyntaxException {

        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle();

        int x = (int) Math.round(player.getX() + 3 * look.x);
        int y = (int) Math.round(player.getY());
        int z = (int) Math.round(player.getZ() + 3 * look.z);

        BlockPos pos = new BlockPos(x, y, z);

        WorldGenBase generator =
                TreeGenHelper.getWorldGen(treeName, player, pos);

        return TreeGenHelper.generateTree(generator, level, pos);
    }
}
