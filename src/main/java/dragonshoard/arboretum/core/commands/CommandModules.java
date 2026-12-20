
package dragonshoard.arboretum.core.commands;

import java.util.Set;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import dragonshoard.arboretum.api.modules.ForestryModule;
import dragonshoard.arboretum.api.modules.IForestryModule;
import dragonshoard.arboretum.core.config.Constants;
import dragonshoard.arboretum.modules.ModuleManager;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public final class CommandModules {

    private CommandModules() {
    }

    public static void registerCommands(
            CommandDispatcher<CommandSourceStack> dispatcher) {

        dispatcher.register(
                Commands.literal(Constants.ASSETS)
                        .then(createModuleCommand("module"))
                        .then(createModuleCommand("mod"))
        );
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack>
            createModuleCommand(String name) {

        return Commands.literal(name)
                .executes(context -> {
                    listModules(context.getSource());
                    return 1;
                })
                .then(
                        Commands.literal("info")
                                .then(
                                        Commands.argument(
                                                "module",
                                                StringArgumentType.word()
                                        )
                                        .suggests(SUGGEST_MODULES)
                                        .executes(context -> {
                                            String moduleId =
                                                    StringArgumentType.getString(
                                                            context,
                                                            "module"
                                                    );

                                            return showModuleInfo(
                                                    context.getSource(),
                                                    moduleId
                                            );
                                        })
                                )
                );
    }

    private static final SuggestionProvider<CommandSourceStack>
            SUGGEST_MODULES = (context, builder) -> {

        for (IForestryModule module : ModuleManager.getLoadedModules()) {
            ForestryModule info =
                    module.getClass().getAnnotation(ForestryModule.class);

            if (info != null) {
                builder.suggest(info.moduleID());
                builder.suggest(info.name());
            }
        }

        return builder.buildFuture();
    };

    private static void listModules(CommandSourceStack source) {

        MutableComponent moduleList = Component.empty();

        boolean first = true;

        for (IForestryModule module : ModuleManager.getLoadedModules()) {
            if (!first) {
                moduleList.append(Component.literal(", "));
            }

            moduleList.append(makeListEntry(module));
            first = false;
        }

        source.sendSuccess(() -> moduleList, false);
    }

    private static Component makeListEntry(IForestryModule module) {

        ForestryModule info =
                module.getClass().getAnnotation(ForestryModule.class);

        ChatFormatting formatting = module.isAvailable()
                ? ChatFormatting.GREEN
                : ChatFormatting.RED;

        String entry;

        if (info != null) {
            entry = info.moduleID();

            if (!info.version().isEmpty()) {
                entry += " (" + info.version() + ")";
            }
        } else {
            entry = "???";
        }

        return Component.literal(entry).withStyle(formatting);
    }

    private static int showModuleInfo(
            CommandSourceStack source,
            String moduleId) {

        IForestryModule found = null;

        Set<IForestryModule> modules = ModuleManager.getLoadedModules();

        for (IForestryModule module : modules) {
            ForestryModule info =
                    module.getClass().getAnnotation(ForestryModule.class);

            if (info == null) {
                continue;
            }

            if (info.moduleID().equalsIgnoreCase(moduleId)
                    || info.name().equalsIgnoreCase(moduleId)) {
                found = module;
                break;
            }
        }

        if (found == null) {
            source.sendFailure(
                    Component.translatable(
                            "for.chat.modules.error",
                            moduleId
                    )
            );
            return 0;
        }

        ForestryModule info =
                found.getClass().getAnnotation(ForestryModule.class);

        if (info == null) {
            return 0;
        }

        ChatFormatting statusColor = found.isAvailable()
                ? ChatFormatting.GREEN
                : ChatFormatting.RED;

        source.sendSuccess(
                () -> Component.literal("Module: " + info.name())
                        .withStyle(statusColor),
                false
        );

        if (!info.version().isEmpty()) {
            sendInfo(source, "Version: " + info.version());
        }

        if (!info.author().isEmpty()) {
            sendInfo(source, "Author(s): " + info.author());
        }

        if (!info.url().isEmpty()) {
            sendInfo(source, "URL: " + info.url());
        }

        if (!info.unlocalizedDescription().isEmpty()) {
            source.sendSuccess(
                    () -> Component.translatable(
                            info.unlocalizedDescription()
                    ),
                    false
            );
        }

        return 1;
    }

    private static void sendInfo(
            CommandSourceStack source,
            String message) {

        source.sendSuccess(
                () -> Component.literal(message)
                        .withStyle(ChatFormatting.BLUE),
                false
        );
    }
}
