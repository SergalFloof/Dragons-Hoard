
package dragonshoard.arboretum.arboriculture.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import dragonshoard.arboretum.core.commands.CommandMode;
import dragonshoard.arboretum.core.commands.CommandSaveStats;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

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
