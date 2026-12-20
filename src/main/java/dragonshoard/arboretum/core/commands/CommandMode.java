package dragonshoard.arboretum.core.commands;

import java.util.Arrays;
import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.Supplier;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;

public final class CommandMode {

    private CommandMode() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register(
            Supplier<String[]> modeNames,
            Function<Level, String> getModeName,
            BiPredicate<Level, String> setMode,
            Function<String, Iterable<String>> getDescription
    ) {
        String[] modes = modeNames.get();

        SuggestionProvider<CommandSourceStack> suggestions =
                (context, builder) ->
                        SharedSuggestionProvider.suggest(
                                Arrays.asList(modes),
                                builder
                        );

        return Commands.literal("mode")
                .then(Commands.literal("info")
                        .executes(context -> {
                            CommandSourceStack source = context.getSource();

                            String currentMode = getModeName.apply(
                                    source.getLevel()
                            );

                            String worldName = source.getLevel()
                                    .getServer()
                                    .getWorldData()
                                    .getLevelName();

                            source.sendSuccess(
                                    () -> Component.translatable(
                                            "for.chat.command.dragonshoard.arboretum.mode.info.current",
                                            currentMode,
                                            worldName
                                    ),
                                    false
                            );

                            source.sendSuccess(
                                    () -> Component.translatable(
                                            "for.chat.command.dragonshoard.arboretum.mode.info.available",
                                            String.join(", ", modes)
                                    ),
                                    false
                            );

                            return 1;
                        })
                        .then(Commands.argument(
                                "mode",
                                StringArgumentType.word()
                        ).suggests(suggestions)
                                .executes(context -> {
                                    String modeName =
                                            StringArgumentType.getString(
                                                    context,
                                                    "mode"
                                            );

                                    boolean found = Arrays.stream(modes)
                                            .anyMatch(name ->
                                                    name.equalsIgnoreCase(modeName)
                                            );

                                    if (!found) {
                                        context.getSource().sendFailure(
                                                Component.translatable(
                                                        "for.chat.command.dragonshoard.arboretum.mode.info.error",
                                                        modeName
                                                )
                                        );

                                        return 0;
                                    }

                                    context.getSource().sendSuccess(
                                            () -> Component.literal(modeName)
                                                    .withStyle(ChatFormatting.GREEN),
                                            false
                                    );

                                    for (String description :
                                            getDescription.apply(modeName)) {
                                        context.getSource().sendSuccess(
                                                () -> Component.translatable(
                                                        "for." + description
                                                ),
                                                false
                                        );
                                    }

                                    return 1;
                                })
                        )
                )
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument(
                                "mode",
                                StringArgumentType.word()
                        ).suggests(suggestions)
                                .executes(context -> {
                                    CommandSourceStack source =
                                            context.getSource();

                                    String modeName =
                                            StringArgumentType.getString(
                                                    context,
                                                    "mode"
                                            );

                                    if (setMode.test(
                                            source.getLevel(),
                                            modeName
                                    )) {
                                        source.sendSuccess(
                                                () -> Component.translatable(
                                                        "for.chat.command.dragonshoard.arboretum.mode.set.success",
                                                        modeName
                                                ),
                                                false
                                        );

                                        return 1;
                                    }

                                    source.sendFailure(
                                            Component.translatable(
                                                    "for.chat.command.dragonshoard.arboretum.mode.set.error",
                                                    modeName
                                            )
                                    );

                                    source.sendFailure(
                                            Component.translatable(
                                                    "for.chat.command.dragonshoard.arboretum.mode.info.available",
                                                    String.join(", ", modes)
                                            )
                                    );

                                    return 0;
                                })
                        )
                );
    }
}