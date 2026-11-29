package dragonshoard.forestry.core.commands;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DateFormat;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.function.Function;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.exceptions.CommandSyntaxException;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;

import dragonshoard.forestry.api.genetics.AlleleManager;
import dragonshoard.forestry.api.genetics.IAlleleSpecies;
import dragonshoard.forestry.api.genetics.IBreedingTracker;
import dragonshoard.forestry.core.config.Constants;
import dragonshoard.forestry.core.proxy.Proxies;
import dragonshoard.forestry.core.utils.Log;
import dragonshoard.forestry.core.utils.StringUtil;
import dragonshoard.forestry.core.utils.Translator;

public final class CommandSaveStats {

    private static final String discoveredSymbol;
    private static final String blacklistedSymbol;
    private static final String notCountedSymbol;

    static {
        discoveredSymbol = Translator.translateToLocal(
                "for.chat.command.dragonshoard.forestry.stats.save.key.discovered.symbol"
        );
        blacklistedSymbol = Translator.translateToLocal(
                "for.chat.command.dragonshoard.forestry.stats.save.key.blacklisted.symbol"
        );
        notCountedSymbol = Translator.translateToLocal(
                "for.chat.command.dragonshoard.forestry.stats.save.key.notCounted.symbol"
        );
    }

    private CommandSaveStats() {
    }

    public static LiteralArgumentBuilder<CommandSourceStack> register(
            IStatsSaveHelper saveHelper,
            Function<Level, String> getModeName
    ) {
        return Commands.literal("save")
                .executes(context -> saveStats(
                        context.getSource(),
                        context.getSource().getPlayerOrException(),
                        saveHelper,
                        getModeName
                ))
                .then(Commands.argument(
                        "player",
                        EntityArgument.player()
                ).executes(context -> saveStats(
                        context.getSource(),
                        EntityArgument.getPlayer(context, "player"),
                        saveHelper,
                        getModeName
                )));
    }

    private static int saveStats(
            CommandSourceStack source,
            ServerPlayer player,
            IStatsSaveHelper saveHelper,
            Function<Level, String> getModeName
    ) throws CommandSyntaxException {
        Level level = source.getLevel();

        Collection<String> statistics = new ArrayList<>();

        String newLine = System.lineSeparator();
        String date = DateFormat.getInstance().format(new Date());

        statistics.add(Translator.translateToLocalFormatted(
                saveHelper.getUnlocalizedSaveStatsString(),
                player.getName().getString(),
                date
        ));
        statistics.add("");

        statistics.add(Translator.translateToLocalFormatted(
                "for.chat.command.dragonshoard.forestry.stats.save.mode",
                getModeName.apply(level)
        ));
        statistics.add("");

        IBreedingTracker tracker = saveHelper.getBreedingTracker(
                level,
                player.getGameProfile()
        );

        saveHelper.addExtraInfo(statistics, tracker);

        Collection<IAlleleSpecies> species = saveHelper.getSpecies();

        String speciesCount = Translator.translateToLocal("for.gui.speciescount");
        String speciesCountLine = String.format(
                "%s (%s):",
                speciesCount,
                species.size()
        );

        statistics.add(speciesCountLine);
        statistics.add(StringUtil.line(speciesCountLine.length()));

        statistics.add(
                discoveredSymbol + ": " +
                Translator.translateToLocal(
                        "for.chat.command.dragonshoard.forestry.stats.save.key.discovered"
                )
        );
        statistics.add(
                blacklistedSymbol + ": " +
                Translator.translateToLocal(
                        "for.chat.command.dragonshoard.forestry.stats.save.key.blacklisted"
                )
        );
        statistics.add(
                notCountedSymbol + ": " +
                Translator.translateToLocal(
                        "for.chat.command.dragonshoard.forestry.stats.save.key.notCounted"
                )
        );
        statistics.add("");

        String header = generateSpeciesListHeader();

        statistics.add(header);
        statistics.add(StringUtil.line(header.length()));
        statistics.add("");

        for (IAlleleSpecies allele : species) {
            statistics.add(generateSpeciesListEntry(allele, tracker));
        }

        Path file = Proxies.common.getForestryRoot()
                .toPath()
                .resolve("config")
                .resolve(Constants.ASSETS)
                .resolve("stats")
                .resolve(
                        player.getGameProfile().getName()
                                + "-"
                                + saveHelper.getFileSuffix()
                                + ".log"
                );

        try {
            Path folder = file.getParent();

            if (folder != null) {
                Files.createDirectories(folder);
            }

            try (BufferedWriter writer = Files.newBufferedWriter(
                    file,
                    StandardCharsets.UTF_8
            )) {
                writer.write("# " + Constants.ASSETS + newLine);
                writer.write("# " + Constants.VERSION + newLine);

                for (String line : statistics) {
                    writer.write(line);
                    writer.write(newLine);
                }
            }

        } catch (IOException exception) {
            source.sendFailure(Component.translatable(
                    "for.chat.command.dragonshoard.forestry.stats.save.error3"
            ));

            Log.error(
                    Translator.translateToLocal(
                            "for.chat.command.dragonshoard.forestry.stats.save.error3"
                    ),
                    exception
            );

            return 0;
        }

        source.sendSuccess(
                () -> Component.translatable(
                        "for.chat.command.dragonshoard.forestry.stats.save.saved",
                        player.getDisplayName()
                ),
                false
        );

        return 1;
    }

    private static String generateSpeciesListHeader() {
        String authority = Translator.translateToLocal(
                "for.gui.alyzer.authority"
        );
        String species = Translator.translateToLocal(
                "for.gui.species"
        );

        return speciesListEntry(
                discoveredSymbol,
                blacklistedSymbol,
                notCountedSymbol,
                "UID",
                species,
                authority
        );
    }

    private static String generateSpeciesListEntry(
            IAlleleSpecies species,
            IBreedingTracker tracker
    ) {
        String discovered = "";

        if (tracker.isDiscovered(species)) {
            discovered = discoveredSymbol;
        }

        String blacklisted = "";

        if (AlleleManager.alleleRegistry.isBlacklisted(species.getUID())) {
            blacklisted = blacklistedSymbol;
        }

        String notCounted = "";

        if (!species.isCounted()) {
            notCounted = notCountedSymbol;
        }

        return speciesListEntry(
                discovered,
                blacklisted,
                notCounted,
                species.getUID(),
                species.getAlleleName(),
                species.getAuthority()
        );
    }

    private static String speciesListEntry(
            String discovered,
            String blacklisted,
            String notCounted,
            String uid,
            String speciesName,
            String authority
    ) {
        return String.format(
                "[ %-2s ] [ %-2s ] [ %-2s ]\t%-40s %-20s %-20s",
                discovered,
                blacklisted,
                notCounted,
                uid,
                speciesName,
                authority
        );
    }
}