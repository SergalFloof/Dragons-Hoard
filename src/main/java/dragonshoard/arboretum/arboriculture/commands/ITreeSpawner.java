package dragonshoard.arboretum.arboriculture.commands;

import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.server.level.ServerPlayer;

public interface ITreeSpawner {

    boolean spawn(
            CommandSourceStack source,
            String treeName,
            ServerPlayer player
    ) throws CommandSyntaxException;
}