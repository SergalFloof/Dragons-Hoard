
package dragonshoard.arboretum.core.commands;

import com.mojang.brigadier.CommandDispatcher;

import dragonshoard.arboretum.core.config.Constants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class RootCommand {

    public static final String ROOT_COMMAND_NAME = Constants.MOD_ID;
    public static final String ROOT_COMMAND_ALIAS = "for";

    private RootCommand() {
    }

    public static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher) {

        // Register the main Dragons-Hoard command.
        dispatcher.register(
                Commands.literal(ROOT_COMMAND_NAME)
                        .executes(context -> {
                            sendHelp(context.getSource());
                            return 1;
                        })
                        .then(Commands.literal("help")
                                .executes(context -> {
                                    sendHelp(context.getSource());
                                    return 1;
                                }))
        );

        // Register the short alias and redirect it to the main command.
        dispatcher.register(
                Commands.literal(ROOT_COMMAND_ALIAS)
                        .redirect(dispatcher.getRoot()
                                .getChild(ROOT_COMMAND_NAME))
        );
    }

    private static void sendHelp(CommandSourceStack source) {
        source.sendSuccess(
                () -> Component.translatable(
                        "for.chat.command.dragonshoard.arboretum.format",
                        ROOT_COMMAND_NAME
                ),
                false
        );

        source.sendSuccess(
                () -> Component.translatable(
                        "for.chat.command.aliases",
                        ROOT_COMMAND_ALIAS
                ),
                false
        );

        source.sendSuccess(
                () -> Component.translatable(
                        "for.chat.command.dragonshoard.arboretum.help"
                ),
                false
        );
    }
}
