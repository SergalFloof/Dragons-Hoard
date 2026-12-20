package dragonshoard.arboretum.apiculture.commands;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import dragonshoard.arboretum.core.commands.CommandMode;
import dragonshoard.arboretum.core.commands.CommandSaveStats;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

public final class CommandBee {

    private CommandBee() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register() {
        return createCommand("bee");
    }

    public static LiteralArgumentBuilder<CommandSourceStack> registerAlias() {
        return createCommand("beekeeping");
    }

    private static LiteralArgumentBuilder<CommandSourceStack> createCommand(
            String name
    ) {
        BeeModeHelper modeHelper = new BeeModeHelper();
        BeeStatsSaveHelper saveHelper = new BeeStatsSaveHelper();

        return Commands.literal(name)
                .then(CommandMode.register(
                        modeHelper::getModeNames,
                        modeHelper::getModeName,
                        modeHelper::setMode,
                        modeHelper::getDescription
                ))
                .then(CommandSaveStats.register(
                        saveHelper,
                        modeHelper::getModeName
                ))
                .then(CommandBeeGive.register());
    }
}