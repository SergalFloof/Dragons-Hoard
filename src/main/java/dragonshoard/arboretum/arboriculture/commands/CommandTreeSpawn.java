package dragonshoard.arboretum.arboriculture.commands;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import dragonshoard.arboretum.api.arboriculture.IAlleleTreeSpecies;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.server.level.ServerPlayer;

public final class CommandTreeSpawn {

    private CommandTreeSpawn() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register(
            String name,
            ITreeSpawner treeSpawner
    ) {
        SuggestionProvider<CommandSourceStack> suggestions =
                (context, builder) ->
                        SharedSuggestionProvider.suggest(
                                getSpecies(),
                                builder
                        );

        return Commands.literal(name)
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument(
                        "species",
                        StringArgumentType.word()
                ).suggests(suggestions)
                        .executes(context -> {
                            CommandSourceStack source = context.getSource();
                            ServerPlayer player = source.getPlayerOrException();

                            String treeName = StringArgumentType.getString(
                                    context,
                                    "species"
                            );

                            return treeSpawner.spawn(
                                    source,
                                    treeName,
                                    player
                            ) ? Command.SINGLE_SUCCESS : 0;
                        })
                );
    }

    private static List<String> getSpecies() {
        List<String> species = new ArrayList<>();

        for (var allele :
                AlleleManager.alleleRegistry.getRegisteredAlleles().values()) {
            if (allele instanceof IAlleleTreeSpecies) {
                species.add(
                        allele.getAlleleName().replaceAll("\\s", "")
                );
            }
        }

        return species;
    }
}