
package dragonshoard.forestry.arboriculture.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

import dragonshoard.forestry.core.commands.CommandMode;
import dragonshoard.forestry.core.commands.CommandSaveStats;

public final class CommandTree {

    private CommandTree() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        TreeStatsSaveHelper saveHelper = new TreeStatsSaveHelper();
        TreeModeHelper modeHelper = new TreeModeHelper();

        return Commands.literal("tree")
                .then(CommandTreeSpawn.register(
                        "spawnTree",
                        new TreeSpawner()
                ))
                .then(CommandTreeSpawn.register(
                        "spawnForest",
                        new ForestSpawner()
                ))
                .then(CommandMode.register(
                        modeHelper::getModeNames,
                        modeHelper::getModeName,
                        modeHelper::setMode,
                        modeHelper::getDescription
                ))
                .then(CommandSaveStats.register(
                        saveHelper,
                        modeHelper::getModeName
                ));
    }
}
