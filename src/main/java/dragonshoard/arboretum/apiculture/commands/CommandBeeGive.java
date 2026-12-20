package dragonshoard.arboretum.apiculture.commands;

import java.util.ArrayList;
import java.util.List;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;

import dragonshoard.arboretum.api.apiculture.BeeManager;
import dragonshoard.arboretum.api.apiculture.EnumBeeType;
import dragonshoard.arboretum.api.apiculture.IAlleleBeeSpecies;
import dragonshoard.arboretum.api.apiculture.IBee;
import dragonshoard.arboretum.api.apiculture.IBeeGenome;
import dragonshoard.arboretum.api.genetics.AlleleManager;
import dragonshoard.arboretum.api.genetics.IAllele;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class CommandBeeGive {

    private static final DynamicCommandExceptionType SPECIES_NOT_FOUND =
            new DynamicCommandExceptionType(name ->
                    Component.literal(
                            "Could not find species with Name or UID " + name
                    )
            );
    private static final DynamicCommandExceptionType INVALID_BEE_TYPE =
            new DynamicCommandExceptionType(name ->
                    Component.literal("Unknown bee type: " + name)
            );

    private static final SuggestionProvider<CommandSourceStack> SPECIES_SUGGESTIONS =
            (context, builder) ->
                    SharedSuggestionProvider.suggest(getSpecies(), builder);

    private static final SuggestionProvider<CommandSourceStack> BEE_TYPE_SUGGESTIONS =
            (context, builder) ->
                    SharedSuggestionProvider.suggest(getBeeTypes(), builder);

    private CommandBeeGive() {
    }

    public static com.mojang.brigadier.builder.LiteralArgumentBuilder<CommandSourceStack> register() {
        return Commands.literal("give")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument(
                        "species",
                        StringArgumentType.word()
                ).suggests(SPECIES_SUGGESTIONS)
                        .then(Commands.argument(
                                "type",
                                StringArgumentType.word()
                        ).suggests(BEE_TYPE_SUGGESTIONS)
                                .executes(context -> giveBee(
                                        context.getSource(),
                                        StringArgumentType.getString(
                                                context,
                                                "species"
                                        ),
                                        StringArgumentType.getString(
                                                context,
                                                "type"
                                        ),
                                        context.getSource().getPlayerOrException()
                                ))
                                .then(Commands.argument(
                                        "player",
                                        EntityArgument.player()
                                ).executes(context -> giveBee(
                                        context.getSource(),
                                        StringArgumentType.getString(
                                                context,
                                                "species"
                                        ),
                                        StringArgumentType.getString(
                                                context,
                                                "type"
                                        ),
                                        EntityArgument.getPlayer(
                                                context,
                                                "player"
                                        )
                                )))
                        )
                );
    }

    private static int giveBee(
            CommandSourceStack source,
            String speciesName,
            String beeTypeName,
            ServerPlayer player
    ) throws CommandSyntaxException {

        IBeeGenome beeGenome = getBeeGenome(speciesName);
        EnumBeeType beeType = getBeeType(beeTypeName);

        if (beeType == null) {
            throw INVALID_BEE_TYPE.create(beeTypeName);
        }

        IBee bee = BeeManager.beeRoot.getBee(beeGenome);

        if (beeType == EnumBeeType.QUEEN) {
            bee.mate(bee);
        }

        ItemStack beeStack =
                BeeManager.beeRoot.getMemberStack(bee, beeType);

        player.drop(beeStack, false);

        source.sendSuccess(
                () -> Component.translatable(
                        "for.chat.command.dragonshoard.arboretum.bee.give.given",
                        player.getName(),
                        bee.getGenome().getPrimary().getAlleleName(),
                        beeType.getName()
                ),
                false
        );

        return 1;
    }

    private static IBeeGenome getBeeGenome(
            String speciesName
    ) throws CommandSyntaxException {

        IAlleleBeeSpecies species = null;

        IAllele allele =
                AlleleManager.alleleRegistry.getAllele(speciesName);

        if (allele instanceof IAlleleBeeSpecies beeSpecies) {
            species = beeSpecies;
        }

        if (species == null) {
            for (IAllele registeredAllele :
                    AlleleManager.alleleRegistry
                            .getRegisteredAlleles().values()) {

                if (registeredAllele instanceof IAlleleBeeSpecies beeSpecies
                        && registeredAllele.getAlleleName()
                                .equals(speciesName)) {
                    species = beeSpecies;
                    break;
                }
            }
        }

        if (species == null) {
            throw SPECIES_NOT_FOUND.create(speciesName);
        }

        IAllele[] template =
                BeeManager.beeRoot.getTemplate(species);

        return BeeManager.beeRoot.templateAsGenome(template);
    }

    private static String[] getSpecies() {
        List<String> species = new ArrayList<>();

        for (IAllele allele :
                AlleleManager.alleleRegistry
                        .getRegisteredAlleles().values()) {

            if (allele instanceof IAlleleBeeSpecies) {
                species.add(allele.getAlleleName());
            }
        }

        return species.toArray(String[]::new);
    }

    private static String[] getBeeTypes() {
        List<String> beeTypes = new ArrayList<>();

        for (EnumBeeType beeType : EnumBeeType.values()) {
            beeTypes.add(beeType.getName());
        }

        return beeTypes.toArray(String[]::new);
    }

    private static EnumBeeType getBeeType(String beeTypeName) {
        for (EnumBeeType beeType : EnumBeeType.values()) {
            if (beeType.getName().equalsIgnoreCase(beeTypeName)) {
                return beeType;
            }
        }

        return null;
    }
}